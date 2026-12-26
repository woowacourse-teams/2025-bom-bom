package me.bombom.api.v1.league.scheduler;

import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.league.service.LeagueDemotionNotificationService;
import me.bombom.api.v1.league.service.LeagueWeekService;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LeagueScheduler {

    private static final String TIME_ZONE = "Asia/Seoul";

    private final LeagueWeekService leagueWeekService;
    private final LeagueDemotionNotificationService leagueDemotionNotificationService;

    /**
     * 이번 주 리그가 없으면 연다. 월요일 0시 20초에 지난주를 마감하고 새 조를 짠다.
     *
     * <p>10분마다 확인하는 이유는 월요일 0시에 서버가 배포 중이었거나 실패했어도 다음 확인에서 이어 가기 위해서다.
     * 20초를 두는 것은 일요일 자정 직전에 읽은 비동기 읽기 이벤트가 먼저 끝나게 하려는 것이다.
     */
    @Scheduled(cron = "${bombom.league.open-cron:20 */10 * * * *}", zone = TIME_ZONE)
    @SchedulerLock(name = "open_league_week", lockAtLeastFor = "PT4S", lockAtMostFor = "PT5M")
    public void openLeagueWeek() {
        leagueWeekService.openThisWeekIfAbsent();
    }

    /**
     * 푸시 서버가 일요일 19시에 보내므로, 그사이 읽은 회원이 받지 않도록 바로 앞에 대상을 고른다.
     */
    @Scheduled(cron = "${bombom.league.demotion-notification-cron:0 57 18 * * SUN}", zone = TIME_ZONE)
    @SchedulerLock(name = "create_league_demotion_notifications", lockAtLeastFor = "PT4S", lockAtMostFor = "PT2M")
    public void createDemotionNotifications() {
        leagueDemotionNotificationService.createForThisWeekIfAbsent();
    }
}
