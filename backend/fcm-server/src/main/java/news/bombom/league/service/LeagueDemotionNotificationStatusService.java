package news.bombom.league.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import news.bombom.league.domain.LeagueDemotionNotification;
import news.bombom.league.repository.LeagueDemotionNotificationRepository;
import news.bombom.notification.dto.response.NotificationResultResponse;
import news.bombom.notification.service.NotificationStatusHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LeagueDemotionNotificationStatusService
        implements NotificationStatusHandler<LeagueDemotionNotification> {

    private final LeagueDemotionNotificationRepository notificationRepository;

    @Override
    @Transactional
    public void updateStatus(LeagueDemotionNotification notification, NotificationResultResponse result) {
        if (result.successCount() > 0) {
            notification.markSent();
            notificationRepository.save(notification);
            log.info("리그 강등 알림 발송 완료: notificationId={}, 성공={}, 실패={}, 스킵={}",
                    notification.getId(), result.successCount(), result.failCount(), result.skippedCount());
            return;
        }
        if (result.skippedCount() == result.totalDevices()) {
            notification.markSkipped();
            notificationRepository.save(notification);
            log.info("리그 강등 알림 모든 기기 스킵: notificationId={}, 스킵={}",
                    notification.getId(), result.skippedCount());
            return;
        }

        notification.markFailed(result.errorMessages());
        notificationRepository.save(notification);
        log.error("리그 강등 알림 모든 기기 발송 실패: notificationId={}", notification.getId());
    }

    @Override
    @Transactional
    public void markAsFailed(LeagueDemotionNotification notification, String reason) {
        log.info("리그 강등 알림을 보낼 기기가 없습니다: memberId={}, reason={}", notification.getMemberId(), reason);
        notification.markFailed(reason);
        notificationRepository.save(notification);
    }

    @Override
    @Transactional
    public void handleRejected(LeagueDemotionNotification notification) {
        log.info("리그 강등 알림 수신 거부: memberId={}", notification.getMemberId());
        notification.markSkipped();
        notificationRepository.save(notification);
    }
}
