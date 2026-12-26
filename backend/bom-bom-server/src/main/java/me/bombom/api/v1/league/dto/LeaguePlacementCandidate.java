package me.bombom.api.v1.league.dto;

import java.util.Comparator;

/**
 * 첫 주 배치 대상. 최근 4주에 읽은 글 수에 지금 연속 읽기 일수(최대 28일)를 더한 점수로 줄을 세운다.
 */
public record LeaguePlacementCandidate(
        Long memberId,
        long readCount,
        int streakDays
) {

    public static final Comparator<LeaguePlacementCandidate> STRONGEST_FIRST = Comparator
            .comparing(LeaguePlacementCandidate::score, Comparator.reverseOrder())
            .thenComparing(LeaguePlacementCandidate::readCount, Comparator.reverseOrder())
            .thenComparing(LeaguePlacementCandidate::memberId);

    private static final int MAX_STREAK_SCORE = 28;

    public long score() {
        return readCount + Math.min(streakDays, MAX_STREAK_SCORE);
    }
}
