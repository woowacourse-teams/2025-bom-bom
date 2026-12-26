package me.bombom.api.v1.newsletter.scheduler;

import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.newsletter.service.NewsletterRankingAggregationService;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NewsletterRankingScheduler {

    private static final String TIME_ZONE = "Asia/Seoul";

    private final NewsletterRankingAggregationService newsletterRankingAggregationService;

    /**
     * 새벽 글 정리(3시)가 끝나고 아침 메일이 몰리기 전인 4시 20분에 매긴다.
     *
     * <p>그 뒤로도 한 시간마다 확인하는 이유는 처음 배포한 날 바로 순위를 채우고, 새벽에 실패했어도 다음 확인에서
     * 이어 가기 위해서다. 오늘 순위가 이미 있으면 아무것도 하지 않는다.
     */
    @Scheduled(cron = "${bombom.newsletter-ranking.cron:0 20 4-23 * * *}", zone = TIME_ZONE)
    @SchedulerLock(name = "rank_newsletters", lockAtLeastFor = "PT4S", lockAtMostFor = "PT10M")
    public void rankNewsletters() {
        newsletterRankingAggregationService.rankTodayIfAbsent();
    }
}
