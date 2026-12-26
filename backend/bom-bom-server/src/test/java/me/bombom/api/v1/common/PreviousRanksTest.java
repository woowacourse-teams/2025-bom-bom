package me.bombom.api.v1.common;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PreviousRanksTest {

    private static final LocalDate YESTERDAY = LocalDate.of(2026, 12, 27);

    @ParameterizedTest
    @CsvSource({"3, 5, 2", "5, 3, -2", "4, 4, 0"})
    void 어제_순위와_견줘_오르내린_계단_수를_구한다(long rank, long previousRank, long expectedSteps) {
        PreviousRanks previousRanks = new PreviousRanks(YESTERDAY, true);

        assertThat(previousRanks.compare(rank, previousRank)).isEqualTo(new RankChange(expectedSteps, false));
    }

    @Test
    void 어제_순위에_없던_회원은_새로_들어온_것이다() {
        PreviousRanks previousRanks = new PreviousRanks(YESTERDAY, true);

        assertThat(previousRanks.compare(1L, null)).isEqualTo(RankChange.NEW);
    }

    @Test
    void 견줄_어제_순위가_없으면_새로_들어온_것으로_보지_않는다() {
        PreviousRanks previousRanks = PreviousRanks.incomparable(YESTERDAY);

        assertThat(previousRanks.compare(1L, null)).isEqualTo(RankChange.NONE);
    }
}
