package me.bombom.api.v1.bomi.service.unlock;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import me.bombom.api.v1.TestFixture;
import me.bombom.api.v1.badge.domain.BadgeGrade;
import me.bombom.api.v1.badge.domain.ChallengeBadge;
import me.bombom.api.v1.badge.domain.StreakBadge;
import me.bombom.api.v1.badge.repository.BadgeRepository;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.repository.MemberRepository;
import me.bombom.support.integration.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@IntegrationTest
class ChallengeCompleteUnlockJudgeTest {

    @Autowired
    private ChallengeCompleteUnlockJudge challengeCompleteUnlockJudge;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private BadgeRepository badgeRepository;

    @Test
    void 챌린지_배지_수가_기준_이상인_회원만_돌려주고_연속_읽기_배지는_세지_않는다() {
        Member completedOnce = saveMember();
        Member streakOnly = saveMember();
        badgeRepository.save(ChallengeBadge.builder()
                .memberId(completedOnce.getId())
                .grade(BadgeGrade.BRONZE)
                .challengeId(1L)
                .challengeName("챌린지")
                .challengeGeneration(1)
                .build());
        badgeRepository.save(StreakBadge.builder().memberId(streakOnly.getId()).streakDayCount(7).build());
        List<Long> requested = List.of(completedOnce.getId(), streakOnly.getId());

        List<Long> once = challengeCompleteUnlockJudge.findQualifiedMemberIds(requested, 1);
        List<Long> twice = challengeCompleteUnlockJudge.findQualifiedMemberIds(requested, 2);

        assertThat(once).containsExactly(completedOnce.getId());
        assertThat(twice).isEmpty();
    }

    private Member saveMember() {
        return memberRepository.save(TestFixture.uniqueMemberFixture());
    }
}
