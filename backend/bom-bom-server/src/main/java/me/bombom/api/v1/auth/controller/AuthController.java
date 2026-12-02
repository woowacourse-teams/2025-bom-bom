package me.bombom.api.v1.auth.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.bombom.api.v1.auth.dto.CustomOAuth2User;
import me.bombom.api.v1.auth.dto.NativeLoginResponse;
import me.bombom.api.v1.auth.dto.PendingOAuth2Member;
import me.bombom.api.v1.auth.dto.request.NativeLoginRequest;
import me.bombom.api.v1.auth.dto.request.SignupValidateRequest;
import me.bombom.api.v1.auth.enums.OAuth2Provider;
import me.bombom.api.v1.auth.enums.SignupValidateStatus;
import me.bombom.api.v1.auth.service.AppleOAuth2Service;
import me.bombom.api.v1.auth.service.GoogleOAuth2LoginService;
import me.bombom.api.v1.auth.util.UniqueUserInfoGenerator;
import me.bombom.api.v1.common.exception.ErrorDetail;
import me.bombom.api.v1.common.exception.UnauthorizedException;
import me.bombom.api.v1.common.resolver.LoginMember;
import me.bombom.api.v1.literacyquiz.service.LiteracyQuizService;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.dto.request.MemberSignupRequest;
import me.bombom.api.v1.member.service.MemberService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController implements AuthControllerApi{

    private final MemberService memberService;
    private final AppleOAuth2Service appleOAuth2Service;
    private final GoogleOAuth2LoginService googleOAuth2LoginService;
    private final UniqueUserInfoGenerator uniqueUserInfoGenerator;
    private final LiteracyQuizService literacyQuizService;
    @Value("${server.servlet.session.cookie.same-site:None}")
    private String sessionCookieSameSite;

    @Value("${server.servlet.session.cookie.name:JSESSIONID}")
    private String cookieName;
    @Value("${server.servlet.session.cookie.domain:}")
    private String cookieDomain;

    @Override
    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public void signup(@Valid @RequestBody MemberSignupRequest signupRequest, HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            throw new UnauthorizedException(ErrorDetail.MISSING_OAUTH_DATA)
                .addContext("sessionExists", false)
                .addContext("requestedEmail", signupRequest.email());
        }
        PendingOAuth2Member pendingMember = (PendingOAuth2Member) session.getAttribute("pendingMember");
        log.info("회원가입 요청 - sessionId: {}, pendingMember: {}", session.getId(), pendingMember);
        if (pendingMember == null) {
            throw new UnauthorizedException(ErrorDetail.MISSING_OAUTH_DATA)
                .addContext("sessionExists", true)
                .addContext("pendingMemberExists", false)
                .addContext("requestedEmail", signupRequest.email());
        }
        Member newMember = memberService.signup(pendingMember, signupRequest);
        session.removeAttribute("pendingMember");

        establishAuthentication(newMember, request, response);
        linkLiteracyQuizAttempts(newMember.getId(), signupRequest.literacyVisitorId());
    }

    @Override
    @GetMapping("/signup/check")
    public SignupValidateStatus validateSignupField(@Valid @ModelAttribute SignupValidateRequest request) {
        return memberService.validateSignupField(request.field(), request.userInput());
    }

    @Override
    @GetMapping("/login/{provider}")
    public void login(
            @PathVariable("provider") String provider,
            @RequestParam(required = false) String redirectUrl,
            HttpServletResponse response,
            HttpSession httpSession
    ) throws IOException {
        if (StringUtils.hasText(redirectUrl)) {
            httpSession.setAttribute("redirectUrl", redirectUrl);
        }
        response.sendRedirect("/oauth2/authorization/" + provider);
    }

    // 통합 네이티브 엔드포인트: /login/{provider}/native
    @Override
    @PostMapping("/login/{provider}/native")
    public NativeLoginResponse nativeLogin(
            @PathVariable("provider") String provider,
            @Valid @RequestBody(required = false) NativeLoginRequest nativeLoginRequest,
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {
        if (nativeLoginRequest == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "응답 바디가 없습니다.");
            return null;
        }

        Optional<Member> loginResult = loginWithProvider(provider, nativeLoginRequest);
//        if (loginResult.isEmpty()) {
//            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "지원하지 않는 제공자입니다.");
//            return null;
//        }
        return handleNativeResult(nativeLoginRequest, loginResult, request, response);
    }

    @Override
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        if (request.getSession(false) != null) {
            request.getSession(false).invalidate();
            SecurityContextHolder.clearContext();
            expireSessionCookie(response);
        }
    }

    @Override
    @PostMapping("/withdraw")
    public void withdraw(@LoginMember Member member, HttpSession session, HttpServletResponse response) throws IOException {
        String appleAccessToken = (String) session.getAttribute("appleAccessToken");

        // Apple 로그인 사용자이고 Access Token이 없는 경우
        if (member.getProvider().equals("apple") && appleAccessToken == null) {
            log.info("Apple Access Token 없음 - memberId: {}, 세션ID: {}", member.getId(), session.getId());

            // 탈퇴 플래그 저장 후 재로그인 요구
            session.setAttribute("pendingWithdraw", true);
            session.setAttribute("withdrawMemberId", member.getId());
            response.sendRedirect("/oauth2/authorization/apple");
            return;
        }
        log.info("회원 탈퇴 진행 - memberId: {}, provider: {}", member.getId(), member.getProvider());

        // Apple 연동 회원인 경우 토큰 철회 로직 호출
        if ("apple".equals(member.getProvider())) {
            log.info("Apple 연동 회원 탈퇴 - 토큰 철회를 시도합니다. memberId: {}", member.getId());
            boolean revokeSuccess = appleOAuth2Service.revokeToken(appleAccessToken);
            if (revokeSuccess) {
                log.info("Apple Token Revoke 성공 - memberId: {}", member.getId());
            } else {
                log.warn("Apple Token Revoke 실패 - memberId: {}, 탈퇴는 계속 진행됩니다", member.getId());
            }
        }

        memberService.withdraw(member.getId());
        session.invalidate();
        SecurityContextHolder.clearContext();
        expireSessionCookie(response);
        response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    private Optional<Member> loginWithProvider(String provider, NativeLoginRequest nativeLoginRequest) {
        if (OAuth2Provider.APPLE.isEqualProvider(provider)) {
            return appleOAuth2Service.loginWithNative(nativeLoginRequest);
        } else if (OAuth2Provider.GOOGLE.isEqualProvider(provider)) {
            return googleOAuth2LoginService.loginWithNative(nativeLoginRequest);
        }
        return Optional.empty(); // 미지원 provider
    }

    private NativeLoginResponse handleNativeResult(
            NativeLoginRequest nativeLoginRequest,
            Optional<Member> member,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        // 세션 생성 트리거 (컨테이너가 Set-Cookie: JSESSIONID를 설정)
        request.getSession(true);

        if (member.isPresent()) {
            establishAuthentication(member.get(), request, response);

            // 기존 회원 -> 로그인 완료
            return new NativeLoginResponse(true, null, null);
        } else {
            // 신규 회원 -> 회원가입 필요
            String uniqueEmailLocalPart = uniqueUserInfoGenerator.getUniqueEmailLocalPart(nativeLoginRequest.email());
            String uniqueNickname = uniqueUserInfoGenerator.getUniqueNickname(nativeLoginRequest.nickname());
            return new NativeLoginResponse(false, uniqueEmailLocalPart, uniqueNickname);
        }
    }

    /**
     * 비회원으로 푼 문해력 평가 기록을 새 회원에 붙인다. 부가 기능이라 실패해도 가입은 성공으로 둔다.
     * 회원 저장 트랜잭션이 끝난 뒤 따로 실행되므로, 여기서 실패해도 가입이 되돌려지지 않는다.
     */
    private void linkLiteracyQuizAttempts(Long memberId, String visitorId) {
        try {
            literacyQuizService.linkVisitor(memberId, visitorId);
        } catch (Exception exception) {
            log.warn("문해력 평가 기록 연결 실패 - memberId: {}", memberId, exception);
        }
    }

    private void establishAuthentication(Member member, HttpServletRequest request, HttpServletResponse response) {
        request.getSession(true);
        OAuth2AuthenticationToken authentication = createAuthenticationToken(member);
        // 컨트롤러에서 직접 로그인하는 경로에도 세션 고정 방지와 CSRF 갱신을 적용한다.
        new ChangeSessionIdAuthenticationStrategy()
                .onAuthentication(authentication, request, response);
        new CsrfAuthenticationStrategy(
                new HttpSessionCsrfTokenRepository())
                .onAuthentication(authentication, request, response);
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        request.getSession().setAttribute("SPRING_SECURITY_CONTEXT", context);
    }

    private void expireSessionCookie(HttpServletResponse response) {
        Cookie jsid = new Cookie(cookieName, "");
        jsid.setMaxAge(0);
        jsid.setPath("/");
        jsid.setHttpOnly(true);
        jsid.setSecure(true);
        if (StringUtils.hasText(cookieDomain)) {
            jsid.setDomain(cookieDomain);
        }
        response.addCookie(jsid);
        // 세션 발급 시의 SameSite 정책과 일치시킨다.
        String domainAttribute = StringUtils.hasText(cookieDomain) ? "; Domain=" + cookieDomain : "";
        response.addHeader("Set-Cookie", cookieName + "=; Max-Age=0; Path=/" + domainAttribute + "; Secure; HttpOnly; SameSite=" + sessionCookieSameSite);
    }

    private OAuth2AuthenticationToken createAuthenticationToken(Member member) {
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("name", member.getNickname());
        attributes.put("email", member.getEmail());
        attributes.put("profileImageUrl", member.getProfileImageUrl());
        attributes.put("provider", member.getProvider());
        attributes.put("providerId", member.getProviderId());

        CustomOAuth2User customOAuth2User = new CustomOAuth2User(attributes, member, null, null);
        return new OAuth2AuthenticationToken(
                customOAuth2User,
                customOAuth2User.getAuthorities(),
                member.getProvider().toLowerCase()
        );
    }
}
