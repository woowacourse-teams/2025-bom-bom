package me.bombom.api.v1.bomi.service.unlock;

import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.badge.repository.ChallengeBadgeRepository;
import me.bombom.api.v1.bomi.domain.BomiUnlockType;
import org.springframework.stereotype.Component;

/**
 * 챌린지 배지는 수료(동메달 이상)한 챌린지마다 하나씩 발급되므로 배지 수를 수료 횟수로 쓴다.
 */
@Component
@RequiredArgsConstructor
public class ChallengeCompleteUnlockJudge implements BomiUnlockJudge {

    private final ChallengeBadgeRepository challengeBadgeRepository;

    @Override
    public BomiUnlockType type() {
        return BomiUnlockType.CHALLENGE_COMPLETE;
    }

    @Override
    public List<Long> findQualifiedMemberIds(Collection<Long> memberIds, int threshold) {
        return challengeBadgeRepository.findMemberIdsWithBadgeCountAtLeast(memberIds, threshold);
    }
}
