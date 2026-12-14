package news.bombomemail.subscribe.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UnsubscribePatternReloadScheduler {

    private static final String TIME_ZONE = "Asia/Seoul";
    private static final String HOURLY_CRON = "0 0 * * * *";

    private final UnsubscribePatternReloadService unsubscribePatternReloadService;

    @Scheduled(cron = HOURLY_CRON, zone = TIME_ZONE)
    public void reload() {
        unsubscribePatternReloadService.reload();
    }
}
