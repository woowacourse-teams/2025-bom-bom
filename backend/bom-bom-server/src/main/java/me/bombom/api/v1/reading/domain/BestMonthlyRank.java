package me.bombom.api.v1.reading.domain;

import java.util.List;

/**
 * 이달의 독서왕에서 거둔 가장 높은 순위와 그 순위를 한 달들.
 */
public record BestMonthlyRank(long rank, List<Integer> months) {

    public static BestMonthlyRank from(List<MonthlyReadingRankHistory> histories) {
        long bestRank = histories.stream()
                .mapToLong(MonthlyReadingRankHistory::getRankOrder)
                .min()
                .orElseThrow(() -> new IllegalArgumentException("월간 순위 기록이 하나 이상 있어야 합니다."));
        List<Integer> months = histories.stream()
                .filter(history -> history.getRankOrder() == bestRank)
                .map(history -> history.getPeriod().getMonthValue())
                .sorted()
                .toList();
        return new BestMonthlyRank(bestRank, months);
    }
}
