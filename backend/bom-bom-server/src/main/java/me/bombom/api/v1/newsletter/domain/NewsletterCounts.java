package me.bombom.api.v1.newsletter.domain;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.bombom.api.v1.newsletter.dto.NewsletterBirthYearCount;

/**
 * 출생 연도별로 센 수를 순위 연령대별로 모은 것.
 */
public class NewsletterCounts {

    private final Map<NewsletterRankingAgeGroup, Map<Long, Long>> countsByAgeGroup;

    private NewsletterCounts(Map<NewsletterRankingAgeGroup, Map<Long, Long>> countsByAgeGroup) {
        this.countsByAgeGroup = countsByAgeGroup;
    }

    public static NewsletterCounts of(List<NewsletterBirthYearCount> birthYearCounts, int currentYear) {
        Map<NewsletterRankingAgeGroup, Map<Long, Long>> countsByAgeGroup =
                new EnumMap<>(NewsletterRankingAgeGroup.class);
        for (NewsletterBirthYearCount birthYearCount : birthYearCounts) {
            for (NewsletterRankingAgeGroup ageGroup
                    : NewsletterRankingAgeGroup.of(birthYearCount.birthYear(), currentYear)) {
                countsByAgeGroup.computeIfAbsent(ageGroup, key -> new HashMap<>())
                        .merge(birthYearCount.newsletterId(), birthYearCount.count(), Long::sum);
            }
        }
        return new NewsletterCounts(countsByAgeGroup);
    }

    public Map<Long, Long> get(NewsletterRankingAgeGroup ageGroup) {
        return countsByAgeGroup.getOrDefault(ageGroup, Map.of());
    }
}
