package me.bombom.api.v1.bomi.service.unlock;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.bomi.domain.BomiUnlockType;
import me.bombom.api.v1.challenge.repository.ChallengeParticipantRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChallengeJoinUnlockJudge implements BomiUnlockJudge {

    private final ChallengeParticipantRepository challengeParticipantRepository;
    private final Clock clock;

    @Override
    public BomiUnlockType type() {
        return BomiUnlockType.CHALLENGE_JOIN;
    }

    @Override
    public List<Long> findQualifiedMemberIds(Collection<Long> memberIds, int threshold) {
        return challengeParticipantRepository.findMemberIdsWithStartedChallengeCountAtLeast(
                memberIds, threshold, LocalDate.now(clock));
    }
}
