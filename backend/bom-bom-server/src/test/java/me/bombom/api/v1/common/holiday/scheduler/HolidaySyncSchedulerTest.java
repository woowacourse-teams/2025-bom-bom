package me.bombom.api.v1.common.holiday.scheduler;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import me.bombom.api.v1.common.DiscordWebhookNotifier;
import me.bombom.api.v1.common.holiday.service.HolidaySyncService;
import org.junit.jupiter.api.Test;

class HolidaySyncSchedulerTest {

    private final HolidaySyncService holidaySyncService = mock(HolidaySyncService.class);
    private final DiscordWebhookNotifier notifier = mock(DiscordWebhookNotifier.class);

    @Test
    void 월말_선반영_기간_직전에는_이번_달만_동기화한다() {
        schedulerAt("2026-11-23T14:59:59Z").syncHolidays();

        verify(holidaySyncService).syncMonthFrom(LocalDate.of(2026, 11, 23));
        verifyNoMoreInteractions(holidaySyncService);
    }

    @Test
    void 월말_7일의_첫날부터_다음_달_1일도_동기화한다() {
        schedulerAt("2026-11-23T15:00:00Z").syncHolidays();

        verify(holidaySyncService).syncMonthFrom(LocalDate.of(2026, 11, 24));
        verify(holidaySyncService).syncMonthFrom(LocalDate.of(2026, 12, 1));
        verifyNoMoreInteractions(holidaySyncService);
    }

    @Test
    void 말일이_31일이면_25일부터_다음_달을_동기화한다() {
        schedulerAt("2026-12-24T15:00:00Z").syncHolidays();

        verify(holidaySyncService).syncMonthFrom(LocalDate.of(2026, 12, 25));
        verify(holidaySyncService).syncMonthFrom(LocalDate.of(2027, 1, 1));
        verifyNoMoreInteractions(holidaySyncService);
    }

    @Test
    void 연말에는_이번_달_동기화가_실패해도_다음_해_1월을_동기화한다() {
        LocalDate today = LocalDate.of(2026, 12, 31);
        IllegalStateException failure = new IllegalStateException("API 오류");
        doThrow(failure).when(holidaySyncService).syncMonthFrom(today);

        schedulerAt("2026-12-31T00:00:00Z").syncHolidays();

        verify(notifier).sendHolidaySyncErrorNotification(YearMonth.of(2026, 12), failure);
        verify(holidaySyncService).syncMonthFrom(LocalDate.of(2027, 1, 1));
    }

    private HolidaySyncScheduler schedulerAt(String instant) {
        Clock clock = Clock.fixed(Instant.parse(instant), ZoneId.of("Asia/Seoul"));
        return new HolidaySyncScheduler(clock, holidaySyncService, notifier);
    }
}
