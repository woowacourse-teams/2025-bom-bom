package me.bombom.api.v1.newsletter.domain;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import me.bombom.api.v1.newsletter.dto.DailyFirstArticle;

/**
 * 글 번호는 도착한 순서로 커지므로, 날마다 처음 도착한 글의 번호로 그날 도착한 글의 범위를 자른다.
 *
 * <p>그날 맨 처음 도착한 글이 지워졌으면 남은 글 가운데 첫 글이 경계가 된다. 경계에 있던 글 몇 개만 앞날로 넘어가거나
 * 빠지므로 30일을 합친 열독률에는 거의 영향이 없다.
 */
public class ArticleIdBoundaries {

    private final NavigableMap<LocalDate, Long> firstArticleIds;

    public ArticleIdBoundaries(List<DailyFirstArticle> firstArticles) {
        this.firstArticleIds = firstArticles.stream()
                .collect(Collectors.toMap(
                        DailyFirstArticle::arrivedDate,
                        DailyFirstArticle::articleId,
                        Long::min,
                        TreeMap::new
                ));
    }

    /**
     * 시작일 0시부터 종료일 0시까지 도착한 글의 범위. 그사이 도착한 글이 없으면 비어 있다.
     */
    public Optional<ArticleIdRange> between(LocalDate startDate, LocalDate endDate) {
        Map.Entry<LocalDate, Long> first = firstArticleIds.ceilingEntry(startDate);
        if (first == null || !first.getKey().isBefore(endDate)) {
            return Optional.empty();
        }
        Map.Entry<LocalDate, Long> next = firstArticleIds.ceilingEntry(endDate);
        return Optional.of(new ArticleIdRange(first.getValue(), next == null ? Long.MAX_VALUE : next.getValue()));
    }
}
