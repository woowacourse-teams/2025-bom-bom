package me.bombom.api.v1.reading.config;

import java.time.LocalDate;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;

/**
 * @param recordStartDate 0시 배치가 연속 읽기 일별 결과(continue_reading_daily_result)를 처음 기록한 날짜.
 *                        이 날짜 이전은 기록이 없어 읽은 기록(article_read_history)으로 대신 판정한다.
 *                        기본값은 V39.4.0이 운영에 적용된 날이다.
 */
@ConfigurationProperties("bombom.continue-reading.daily-result")
public record ContinueReadingDailyResultProperties(

        @DefaultValue("2026-12-01") @DateTimeFormat(iso = ISO.DATE) LocalDate recordStartDate
) {
}
