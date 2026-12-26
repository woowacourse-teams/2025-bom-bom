package me.bombom.api.v1.newsletter.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.bombom.api.v1.article.repository.ArticleReadHistoryRepository;
import me.bombom.api.v1.article.repository.ArticleRepository;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.newsletter.domain.ArticleIdBoundaries;
import me.bombom.api.v1.newsletter.domain.NewsletterCounts;
import me.bombom.api.v1.newsletter.domain.NewsletterPublicationStatus;
import me.bombom.api.v1.newsletter.domain.NewsletterRanking;
import me.bombom.api.v1.newsletter.domain.NewsletterRankingAgeGroup;
import me.bombom.api.v1.newsletter.domain.NewsletterRankingSort;
import me.bombom.api.v1.newsletter.domain.NewsletterRanks;
import me.bombom.api.v1.newsletter.dto.NewsletterBirthYearCount;
import me.bombom.api.v1.newsletter.repository.NewsletterDailyReceiptRepository;
import me.bombom.api.v1.newsletter.repository.NewsletterRankingRepository;
import me.bombom.api.v1.subscribe.repository.SubscribeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 하루에 한 번 뉴스레터 순위를 매긴다. 열독률은 어제까지 30일 동안 도착한 글로 계산한다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NewsletterRankingAggregationService {

    private static final int READ_RATE_DAYS = 30;

    private final NewsletterRankingRepository newsletterRankingRepository;
    private final NewsletterDailyReceiptRepository newsletterDailyReceiptRepository;
    private final SubscribeRepository subscribeRepository;
    private final ArticleRepository articleRepository;
    private final ArticleReadHistoryRepository articleReadHistoryRepository;
    private final Clock clock;

    /**
     * READ_COMMITTED라야 INSERT ... SELECT가 article을 잠그지 않아, 메일 서버가 글을 저장하는 데 지장이 없다.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void rankTodayIfAbsent() {
        LocalDate today = LocalDate.now(clock);
        if (newsletterRankingRepository.existsByRankedDate(today)) {
            return;
        }

        LocalDate startDate = today.minusDays(READ_RATE_DAYS);
        ArticleIdBoundaries boundaries = new ArticleIdBoundaries(
                articleRepository.findDailyFirstArticles(startDate.atStartOfDay())
        );
        saveMissingReceipts(startDate, today, boundaries);

        List<NewsletterRanking> rankings = new ArrayList<>();
        rankings.addAll(rankBySubscriberCount(today));
        rankings.addAll(rankByReadRate(startDate, today, boundaries));
        newsletterRankingRepository.saveAll(rankings);
        newsletterRankingRepository.findLastRankedDateBefore(today)
                .ifPresent(newsletterRankingRepository::bulkDeleteBefore);
        log.info("뉴스레터 순위를 매겼습니다. date={}, count={}", today, rankings.size());
    }

    /**
     * 어제까지 아직 세지 않은 날을 모두 센다. 처음 실행하는 날에는 지난 30일을 한꺼번에 센다.
     */
    private void saveMissingReceipts(LocalDate startDate, LocalDate today, ArticleIdBoundaries boundaries) {
        newsletterDailyReceiptRepository.bulkDeleteBefore(startDate);
        LocalDate firstMissingDate = newsletterDailyReceiptRepository.findLastArrivedDate()
                .map(lastDate -> lastDate.plusDays(1))
                .orElse(startDate);
        firstMissingDate.datesUntil(today)
                .forEach(date -> boundaries.between(date, date.plusDays(1))
                        .ifPresent(range -> newsletterDailyReceiptRepository.saveReceipts(
                                date,
                                range.startId(),
                                range.endId()
                        )));
    }

    private List<NewsletterRanking> rankBySubscriberCount(LocalDate today) {
        NewsletterCounts subscriberCounts = NewsletterCounts.of(
                subscribeRepository.countSubscribers(NewsletterPublicationStatus.ACTIVE, Member.LOAD_TEST_PROVIDER),
                today.getYear()
        );
        List<NewsletterRanking> rankings = new ArrayList<>();
        for (NewsletterRankingAgeGroup ageGroup : NewsletterRankingAgeGroup.values()) {
            rankings.addAll(createRankings(
                    today,
                    NewsletterRankingSort.SUBSCRIBER_COUNT,
                    ageGroup,
                    NewsletterRanks.bySubscriberCount(subscriberCounts.get(ageGroup))
            ));
        }
        return rankings;
    }

    private List<NewsletterRanking> rankByReadRate(
            LocalDate startDate,
            LocalDate today,
            ArticleIdBoundaries boundaries
    ) {
        List<NewsletterBirthYearCount> reads = boundaries.between(startDate, today)
                .map(range -> articleReadHistoryRepository.countNewsletterReads(range.startId(), range.endId()))
                .orElseGet(List::of);
        NewsletterCounts receivedCounts = NewsletterCounts.of(
                newsletterDailyReceiptRepository.countReceived(startDate, NewsletterPublicationStatus.ACTIVE),
                today.getYear()
        );
        NewsletterCounts readCounts = NewsletterCounts.of(reads, today.getYear());
        List<NewsletterRanking> rankings = new ArrayList<>();
        for (NewsletterRankingAgeGroup ageGroup : NewsletterRankingAgeGroup.values()) {
            rankings.addAll(createRankings(
                    today,
                    NewsletterRankingSort.READ_RATE,
                    ageGroup,
                    NewsletterRanks.byReadRate(receivedCounts.get(ageGroup), readCounts.get(ageGroup))
            ));
        }
        return rankings;
    }

    private static List<NewsletterRanking> createRankings(
            LocalDate today,
            NewsletterRankingSort sortType,
            NewsletterRankingAgeGroup ageGroup,
            Map<Long, Integer> ranks
    ) {
        return ranks.entrySet()
                .stream()
                .map(rank -> NewsletterRanking.builder()
                        .rankedDate(today)
                        .sortType(sortType)
                        .ageGroup(ageGroup)
                        .newsletterId(rank.getKey())
                        .rankOrder(rank.getValue())
                        .build())
                .toList();
    }
}
