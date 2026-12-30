package me.bombom.api.v1.bomi.service.unlock;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import me.bombom.api.v1.TestFixture;
import me.bombom.api.v1.challenge.domain.Challenge;
import me.bombom.api.v1.challenge.repository.ChallengeParticipantRepository;
import me.bombom.api.v1.challenge.repository.ChallengeRepository;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.repository.MemberRepository;
import me.bombom.support.integration.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@IntegrationTest
class ChallengeJoinUnlockJudgeTest {

    @Autowired
    private ChallengeJoinUnlockJudge challengeJoinUnlockJudge;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private ChallengeRepository challengeRepository;

    @Autowired
    private ChallengeParticipantRepository challengeParticipantRepository;

    @Autowired
    private Clock clock;

    @Test
    void 시작된_챌린지_참여_수가_기준_이상인_회원만_돌려준다() {
        LocalDate today = LocalDate.now(clock);
        Challenge started = saveChallenge(today.minusDays(3));
        Challenge startingToday = saveChallenge(today);
        Member once = saveMember();
        Member twice = saveMember();
        participate(started, once);
        participate(started, twice);
        participate(startingToday, twice);

        List<Long> memberIds = challengeJoinUnlockJudge.findQualifiedMemberIds(List.of(once.getId(), twice.getId()), 2);

        assertThat(memberIds).containsExactly(twice.getId());
    }

    @Test
    void 시작_전_챌린지에만_신청한_회원은_참여로_세지_않는다() {
        Challenge notStarted = saveChallenge(LocalDate.now(clock).plusDays(1));
        Member member = saveMember();
        participate(notStarted, member);

        List<Long> memberIds = challengeJoinUnlockJudge.findQualifiedMemberIds(List.of(member.getId()), 1);

        assertThat(memberIds).isEmpty();
    }

    private Member saveMember() {
        return memberRepository.save(TestFixture.uniqueMemberFixture());
    }

    private Challenge saveChallenge(LocalDate startDate) {
        return challengeRepository.save(
                TestFixture.createChallenge("챌린지", startDate, startDate.plusDays(20), 21, 1L));
    }

    private void participate(Challenge challenge, Member member) {
        challengeParticipantRepository.save(
                TestFixture.createChallengeParticipant(challenge.getId(), member.getId(), 0));
    }
}
