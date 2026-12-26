package me.bombom.api.v1.reading.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class BestMonthlyRankTest {

    @Test
    void 가장_높은_순위와_그_순위를_한_달을_이른_달부터_모은다() {
        BestMonthlyRank bestMonthlyRank = BestMonthlyRank.from(List.of(
                createHistory(11, 3),
                createHistory(9, 5),
                createHistory(10, 3)
        ));

        assertThat(bestMonthlyRank).isEqualTo(new BestMonthlyRank(3, List.of(10, 11)));
    }

    private static MonthlyReadingRankHistory createHistory(int month, long rank) {
        return MonthlyReadingRankHistory.builder()
                .memberId(1L)
                .period(LocalDate.of(2026, month, 1))
                .readCount(10)
                .rankOrder(rank)
                .build();
    }
}
