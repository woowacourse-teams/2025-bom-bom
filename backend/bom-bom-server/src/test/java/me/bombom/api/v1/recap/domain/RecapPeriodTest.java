package me.bombom.api.v1.recap.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.util.LinkedMultiValueMap;

class RecapPeriodTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 26, 10, 30);

    @ParameterizedTest
    @CsvSource({
            "2024-01-01,2025-01-01",
            "2026-02-29,2026-03-01",
            "2026-12-25,2026-12-27",
            "2026-12-24,2026-12-23",
            "2026-1-01,2026-01-02"
    })
    void 잘못된_범위를_거절한다(String start, String end) {
        assertThatThrownBy(() -> period(start, end)).isInstanceOf(CIllegalArgumentException.class);
    }

    @Test
    void 윤년_전체와_가입_월말을_처리한다() {
        assertThat(period("2024-01-01", "2024-12-31").endExclusive()).isEqualTo("2025-01-01T00:00:00");
        LocalDateTime joined = LocalDateTime.of(2024, 1, 31, 23, 59);
        assertThat(period("2024-02-28", "2024-02-28").eligibleSince(joined)).isFalse();
        assertThat(period("2024-02-29", "2024-02-29").eligibleSince(joined)).isTrue();
    }

    @Test
    void 오늘까지_조회하면_현재_시각까지만_마이크로초_단위로_포함한다() {
        var now = NOW.withNano(123456789);
        var period = new RecapPeriod(now.toLocalDate(), now.toLocalDate(), now);

        assertThat(period.endExclusive()).isEqualTo(NOW.withNano(123457000));
    }

    private RecapPeriod period(String start, String end) {
        var params = new LinkedMultiValueMap<String, String>();
        params.add("startDate", start);
        params.add("endDate", end);
        return RecapPeriod.from(params, NOW);
    }
}
