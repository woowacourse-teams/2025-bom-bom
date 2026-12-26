package me.bombom.api.v1.league.config;

import java.time.LocalDate;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;

/**
 * @param startDate 리그를 처음 여는 주의 월요일. 이보다 앞선 주는 열지 않는다. 서버를 주중에 배포하면
 *                  그 주를 바로 열고, 월요일부터 읽은 기록을 XP로 반영한다.
 */
@ConfigurationProperties("bombom.league")
public record LeagueProperties(

        @DefaultValue("2026-12-21") @DateTimeFormat(iso = ISO.DATE) LocalDate startDate
) {
}
