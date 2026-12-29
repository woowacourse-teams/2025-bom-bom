package me.bombom.api.v1.bomi.service.unlock;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import me.bombom.api.v1.TestFixture;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.repository.MemberRepository;
import me.bombom.api.v1.reading.domain.ContinueReadingRealtime;
import me.bombom.api.v1.reading.repository.ContinueReadingRealtimeRepository;
import me.bombom.support.integration.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@IntegrationTest
class StreakDaysUnlockJudgeTest {

    @Autowired
    private StreakDaysUnlockJudge streakDaysUnlockJudge;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private ContinueReadingRealtimeRepository continueReadingRealtimeRepository;

    @Test
    void 최고_연속_읽기_일수가_기준_이상인_회원만_돌려준다() {
        Member below = saveMemberWithStreak(29, 29);
        Member equal = saveMemberWithStreak(30, 30);
        Member above = saveMemberWithStreak(31, 31);

        List<Long> memberIds = streakDaysUnlockJudge.findQualifiedMemberIds(
                List.of(below.getId(), equal.getId(), above.getId()), 30);

        assertThat(memberIds).containsExactlyInAnyOrder(equal.getId(), above.getId());
    }

    @Test
    void 지금_연속_읽기가_끊겨도_과거_최고_기록이_기준_이상이면_돌려준다() {
        Member member = saveMemberWithStreak(0, 100);

        List<Long> memberIds = streakDaysUnlockJudge.findQualifiedMemberIds(List.of(member.getId()), 30);

        assertThat(memberIds).containsExactly(member.getId());
    }

    @Test
    void 조건을_넘어도_요청한_회원이_아니면_돌려주지_않는다() {
        Member requested = saveMemberWithStreak(1, 1);
        saveMemberWithStreak(100, 100);

        List<Long> memberIds = streakDaysUnlockJudge.findQualifiedMemberIds(List.of(requested.getId()), 30);

        assertThat(memberIds).isEmpty();
    }

    private Member saveMemberWithStreak(int dayCount, int maxDayCount) {
        Member member = memberRepository.save(TestFixture.uniqueMemberFixture());
        continueReadingRealtimeRepository.save(ContinueReadingRealtime.builder()
                .memberId(member.getId())
                .dayCount(dayCount)
                .maxDayCount(maxDayCount)
                .build());
        return member;
    }
}
