package me.bombom.api.v1.league.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.bombom.api.v1.auth.dto.CustomOAuth2User;
import me.bombom.api.v1.league.service.LeagueXpService;
import me.bombom.api.v1.member.domain.Member;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 로그인한 회원의 그날 첫 요청에 접속 XP를 준다. 읽지 않아도 하루 한 번 받는다.
 *
 * <p>응답을 만들기 전에 처리해, 첫 화면에서 바로 오른 XP가 보인다. 접속 XP는 부가 기능이므로 실패해도 요청은 그대로 처리한다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LeagueVisitInterceptor implements HandlerInterceptor {

    private final LeagueXpService leagueXpService;
    private final LeagueVisitCache leagueVisitCache;
    private final Clock clock;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        findLoginMemberId().ifPresent(this::recordVisit);
        return true;
    }

    private Optional<Long> findLoginMemberId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomOAuth2User oauth2User)) {
            return Optional.empty();
        }
        return Optional.ofNullable(oauth2User.getMember()).map(Member::getId);
    }

    private void recordVisit(Long memberId) {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDate today = now.toLocalDate();
        if (!leagueVisitCache.addIfAbsent(today, memberId)) {
            return;
        }
        try {
            if (!leagueXpService.addVisitXp(memberId, now)) {
                leagueVisitCache.remove(today, memberId);
            }
        } catch (RuntimeException e) {
            leagueVisitCache.remove(today, memberId);
            log.warn("리그 접속 XP 추가 실패 - memberId={}", memberId, e);
        }
    }
}
