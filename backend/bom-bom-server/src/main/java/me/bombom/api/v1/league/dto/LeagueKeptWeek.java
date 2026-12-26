package me.bombom.api.v1.league.dto;

/**
 * 회원이 주 3일 이상 읽은 주 하나.
 *
 * @param weeksAgo 리그를 여는 주를 기준으로 몇 주 전인지. 바로 지난주가 0이다.
 */
public record LeagueKeptWeek(
        Long memberId,
        long weeksAgo
) {
}
