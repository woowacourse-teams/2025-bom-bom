package me.bombom.api.v1.newsletter.domain;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * 뉴스레터별 값으로 순위를 매긴다. 값이 같으면 공동 순위이고, 다음 순위는 그만큼 건너뛴다.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class NewsletterRanks {

    /** 받은 글이 적으면 몇 명이 읽었는지에 따라 열독률이 크게 흔들려 순위에서 뺀다. */
    private static final int MIN_RECEIVED_COUNT = 300;

    public static Map<Long, Integer> bySubscriberCount(Map<Long, Long> subscriberCounts) {
        return rank(subscriberCounts);
    }

    public static Map<Long, Integer> byReadRate(Map<Long, Long> receivedCounts, Map<Long, Long> readCounts) {
        Map<Long, Double> readRates = receivedCounts.entrySet()
                .stream()
                .filter(received -> received.getValue() >= MIN_RECEIVED_COUNT)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        received -> (double) readCounts.getOrDefault(received.getKey(), 0L) / received.getValue()
                ));
        return rank(readRates);
    }

    private static <T extends Comparable<T>> Map<Long, Integer> rank(Map<Long, T> values) {
        List<Map.Entry<Long, T>> sorted = values.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .toList();
        Map<Long, Integer> ranks = new HashMap<>();
        int rank = 0;
        T previousValue = null;
        for (int index = 0; index < sorted.size(); index++) {
            T value = sorted.get(index).getValue();
            if (!value.equals(previousValue)) {
                rank = index + 1;
                previousValue = value;
            }
            ranks.put(sorted.get(index).getKey(), rank);
        }
        return ranks;
    }
}
