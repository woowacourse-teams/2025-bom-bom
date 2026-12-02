package me.bombom.api.v1.auth.controller;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import me.bombom.api.v1.auth.dto.PendingOAuth2Member;
import me.bombom.api.v1.literacyquiz.service.LiteracyQuizService;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.dto.request.MemberSignupRequest;
import me.bombom.api.v1.member.enums.Gender;
import me.bombom.api.v1.member.service.MemberService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class AuthControllerSignupLiteracyLinkTest {

    private static final long NEW_MEMBER_ID = 7L;
    private static final String VISITOR_ID = "visitor-signup";

    @InjectMocks
    private AuthController authController;

    @Mock
    private MemberService memberService;

    @Mock
    private LiteracyQuizService literacyQuizService;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void 문해력_평가_기록_연결이_실패해도_가입은_성공한다() {
        // given
        MockHttpServletRequest request = requestWithPendingMember();
        MemberSignupRequest signupRequest = new MemberSignupRequest(
                "새회원",
                "new@bombom.news",
                null,
                null,
                VISITOR_ID
        );
        when(memberService.signup(any(), any())).thenReturn(newMember());
        when(literacyQuizService.linkVisitor(NEW_MEMBER_ID, VISITOR_ID))
                .thenThrow(new IllegalStateException("연결 실패"));

        // when & then
        assertThatCode(() -> authController.signup(signupRequest, request, new MockHttpServletResponse()))
                .doesNotThrowAnyException();
        verify(literacyQuizService).linkVisitor(NEW_MEMBER_ID, VISITOR_ID);
    }

    private MockHttpServletRequest requestWithPendingMember() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        PendingOAuth2Member pendingMember = PendingOAuth2Member.builder()
                .provider("google")
                .providerId("new-provider-id")
                .build();
        request.getSession(true).setAttribute("pendingMember", pendingMember);
        return request;
    }

    private Member newMember() {
        return Member.builder()
                .id(NEW_MEMBER_ID)
                .provider("google")
                .providerId("new-provider-id")
                .email("new@bombom.news")
                .nickname("새회원")
                .gender(Gender.NONE)
                .roleId(1L)
                .build();
    }
}
