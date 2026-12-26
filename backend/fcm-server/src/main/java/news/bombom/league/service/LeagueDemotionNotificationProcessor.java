package news.bombom.league.service;

import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import news.bombom.league.domain.LeagueDemotionNotification;
import news.bombom.league.repository.LeagueDemotionNotificationRepository;
import news.bombom.notification.domain.NotificationCategory;
import news.bombom.notification.domain.NotificationStatus;
import news.bombom.notification.scheduler.NotificationProcessor;
import news.bombom.notification.service.NotificationProcessingService;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LeagueDemotionNotificationProcessor implements NotificationProcessor {

    private final LeagueDemotionNotificationRepository notificationRepository;
    private final NotificationProcessingService notificationProcessingService;
    private final LeagueDemotionNotificationStatusService leagueStatusService;

    @Override
    public String type() {
        return NotificationCategory.LEAGUE_DEMOTION.name();
    }

    /**
     * "오늘 하나만 읽으면"이라는 문구는 그날에만 맞으므로, 보내지 못하고 지나간 날의 알림은 보내지 않는다.
     */
    @Override
    public void processPendingNotifications(LocalDateTime now) {
        List<LeagueDemotionNotification> pendingNotifications =
                notificationRepository.findAllByStatusAndCreatedAtGreaterThanEqual(
                        NotificationStatus.PENDING,
                        now.toLocalDate().atStartOfDay()
                );

        log.info("[{}] 처리할 알림 개수: {}", type(), pendingNotifications.size());

        for (LeagueDemotionNotification notification : pendingNotifications) {
            try {
                notificationProcessingService.processNotification(
                        notification,
                        NotificationCategory.LEAGUE_DEMOTION,
                        leagueStatusService
                );
            } catch (Exception e) {
                log.error("[{}] 알림 처리 중 오류 발생: notificationId={}", type(), notification.getId(), e);
            }
        }
    }
}
