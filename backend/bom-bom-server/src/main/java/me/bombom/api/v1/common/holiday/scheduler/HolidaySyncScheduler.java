package me.bombom.api.v1.common.holiday.scheduler;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.bombom.api.v1.common.DiscordWebhookNotifier;
import me.bombom.api.v1.common.holiday.service.HolidaySyncService;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class HolidaySyncScheduler {

    private static final String SEOUL_TIMEZONE = "Asia/Seoul";
    private static final int PREFETCH_DAYS = 7;

    private final Clock clock;
    private final HolidaySyncService holidaySyncService;
    private final DiscordWebhookNotifier discordWebhookNotifier;

    @Scheduled(cron = "${holiday.api.cron}", zone = SEOUL_TIMEZONE)
    @SchedulerLock(name = "sync_holidays", lockAtLeastFor = "PT4S", lockAtMostFor = "PT1M")
    public void syncHolidays() {
        LocalDate today = LocalDate.now(clock);
        log.info("공휴일 동기화 시작");
        syncMonthFrom(today);

        YearMonth currentMonth = YearMonth.from(today);
        if (today.isAfter(currentMonth.atEndOfMonth().minusDays(PREFETCH_DAYS))) {
            syncMonthFrom(currentMonth.plusMonths(1).atDay(1));
        }
    }

    private void syncMonthFrom(LocalDate startDate) {
        try {
            holidaySyncService.syncMonthFrom(startDate);
        } catch (Exception e) {
            log.error("{} 공휴일 동기화에 실패했습니다.", YearMonth.from(startDate), e);
            discordWebhookNotifier.sendHolidaySyncErrorNotification(Year.from(startDate), e);
        }
    }
}
