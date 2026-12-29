package me.bombom.api.v1.bomi.service.unlock;

import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.bomi.domain.BomiUnlockType;
import me.bombom.api.v1.reading.repository.ContinueReadingRealtimeRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StreakDaysUnlockJudge implements BomiUnlockJudge {

    private final ContinueReadingRealtimeRepository continueReadingRealtimeRepository;

    @Override
    public BomiUnlockType type() {
        return BomiUnlockType.STREAK_DAYS;
    }

    @Override
    public List<Long> findQualifiedMemberIds(Collection<Long> memberIds, int threshold) {
        return continueReadingRealtimeRepository.findMemberIdsWithMaxDayCountAtLeast(memberIds, threshold);
    }
}
