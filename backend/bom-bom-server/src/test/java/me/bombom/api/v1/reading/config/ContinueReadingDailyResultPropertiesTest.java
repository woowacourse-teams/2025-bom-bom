package me.bombom.api.v1.reading.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;

class ContinueReadingDailyResultPropertiesTest {

    private static final String PREFIX = "bombom.continue-reading.daily-result";

    @Test
    void 설정이_없으면_운영에_기록이_시작된_날을_쓴다() {
        Binder binder = new Binder(new MapConfigurationPropertySource());

        ContinueReadingDailyResultProperties properties =
                binder.bindOrCreate(PREFIX, ContinueReadingDailyResultProperties.class);

        assertThat(properties.recordStartDate()).isEqualTo(LocalDate.of(2026, 12, 1));
    }

    @Test
    void 설정한_기록_시작일을_ISO_날짜로_읽는다() {
        Binder binder = new Binder(new MapConfigurationPropertySource(
                Map.of(PREFIX + ".record-start-date", "2026-11-24")
        ));

        ContinueReadingDailyResultProperties properties =
                binder.bindOrCreate(PREFIX, ContinueReadingDailyResultProperties.class);

        assertThat(properties.recordStartDate()).isEqualTo(LocalDate.of(2026, 11, 24));
    }
}
