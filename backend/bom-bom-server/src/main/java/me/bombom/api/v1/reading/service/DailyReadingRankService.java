package me.bombom.api.v1.reading.service;

import java.time.Clock;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.common.PreviousRanks;
import me.bombom.api.v1.reading.domain.ReadingRankingType;
import me.bombom.api.v1.reading.domain.RookiePeriod;
import me.bombom.api.v1.reading.repository.DailyReadingRankRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DailyReadingRankService {

    private final DailyReadingRankRepository dailyReadingRankRepository;
    private final Clock clock;

    /**
     * 오늘 순위와 견줄 어제 순위. 매월 1일의 월간 순위는 모두 0부터 다시 세므로 지난달 순위와 견주지 않는다.
     */
    public PreviousRanks getPreviousRanks(ReadingRankingType rankingType) {
        LocalDate today = LocalDate.now(clock);
        LocalDate yesterday = today.minusDays(1);
        if (rankingType == ReadingRankingType.MONTHLY && today.getDayOfMonth() == 1) {
            return PreviousRanks.incomparable(yesterday);
        }
        return new PreviousRanks(
                yesterday,
                dailyReadingRankRepository.existsByRankingTypeAndRankedDate(rankingType, yesterday)
        );
    }

    /**
     * 어제 순위는 자정까지 견주는 데 쓰므로 남기고, 오늘 순위만 다시 쓴다.
     * READ_COMMITTED라야 INSERT ... SELECT가 읽는 표를 잠그지 않아, 그사이의 읽음 처리가 기다리지 않는다.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void saveTodayRanks() {
        LocalDate today = LocalDate.now(clock);
        dailyReadingRankRepository.bulkDeleteAllExcept(today.minusDays(1));
        dailyReadingRankRepository.saveMonthlyRanks(today);
        dailyReadingRankRepository.saveContinueRanks(today);
        dailyReadingRankRepository.saveRookieRanks(today, new RookiePeriod(today).joinedFrom());
    }

    @Transactional
    public void deleteByMemberId(Long memberId) {
        dailyReadingRankRepository.bulkDeleteAllByMemberId(memberId);
    }
}
