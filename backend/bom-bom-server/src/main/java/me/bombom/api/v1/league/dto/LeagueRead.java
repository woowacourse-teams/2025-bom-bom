package me.bombom.api.v1.league.dto;

import java.time.LocalDateTime;

/**
 * 조를 편성하기 전에 이미 읽은 기록 하나.
 *
 * @param arrivedDateTime 글이 도착한 시각. 글이 지워졌으면 null이고 도착한 날 보너스를 주지 않는다.
 */
public record LeagueRead(
        Long memberId,
        LocalDateTime readAt,
        LocalDateTime arrivedDateTime
) {

    public boolean isArrivalDay() {
        return arrivedDateTime != null
                && arrivedDateTime.toLocalDate().isEqual(readAt.toLocalDate());
    }
}
