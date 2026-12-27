package news.bombom.league.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.time.LocalDateTime;
import news.bombom.league.domain.LeagueDemotionNotification;
import news.bombom.league.domain.LeagueTier;
import news.bombom.league.repository.LeagueDemotionNotificationRepository;
import news.bombom.notification.domain.NotificationCategory;
import news.bombom.notification.domain.NotificationStatus;
import news.bombom.notification.dto.response.NotificationResultResponse;
import news.bombom.notification.service.NotificationProcessingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@DataJpaTest
@ActiveProfiles("test")
@Import({LeagueDemotionNotificationProcessor.class, LeagueDemotionNotificationStatusService.class})
class LeagueDemotionNotificationProcessorTest {

    @Autowired
    private LeagueDemotionNotificationProcessor processor;

    @Autowired
    private LeagueDemotionNotificationStatusService statusService;

    @Autowired
    private LeagueDemotionNotificationRepository notificationRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TestEntityManager entityManager;

    @MockitoBean
    private NotificationProcessingService notificationProcessingService;

    @Test
    void 오늘_적재한_알림을_보낸다() {
        LeagueDemotionNotification notification = saveNotification();

        processor.processPendingNotifications(notification.getCreatedAt());

        verify(notificationProcessingService)
                .processNotification(any(), eq(NotificationCategory.LEAGUE_DEMOTION), eq(statusService));
    }

    @Test
    void 보내지_못하고_지나간_날의_알림은_보내지_않는다() {
        LeagueDemotionNotification notification = saveNotification();
        LocalDateTime nextDay = notification.getCreatedAt().plusDays(1);

        processor.processPendingNotifications(nextDay);

        verify(notificationProcessingService, never()).processNotification(any(), any(), any());
    }

    @Test
    void 받지_않겠다고_한_회원의_알림은_SKIPPED로_남기고_다시_보내지_않는다() {
        LeagueDemotionNotification notification = saveNotification();

        statusService.handleRejected(notification);
        processor.processPendingNotifications(notification.getCreatedAt());

        assertThat(notificationRepository.findById(notification.getId()).orElseThrow().getStatus())
                .isEqualTo(NotificationStatus.SKIPPED);
        verify(notificationProcessingService, never()).processNotification(any(), any(), any());
    }

    @Test
    void 한_기기라도_보냈으면_SENT다() {
        LeagueDemotionNotification notification = saveNotification();

        statusService.updateStatus(notification, new NotificationResultResponse(1, 1, 0, ""));

        assertThat(notificationRepository.findById(notification.getId()).orElseThrow().getStatus())
                .isEqualTo(NotificationStatus.SENT);
    }

    @ParameterizedTest
    @ValueSource(strings = {"VIBRANIUM", "AURORA"})
    void API_서버가_오로라를_어느_이름으로_저장해도_읽는다(String storedTier) {
        LeagueDemotionNotification notification = saveNotification();
        jdbcTemplate.update("UPDATE league_demotion_notification SET tier = ?", storedTier);
        entityManager.clear();

        assertThat(notificationRepository.findById(notification.getId()).orElseThrow().getTier())
                .isEqualTo(LeagueTier.AURORA);
    }

    private LeagueDemotionNotification saveNotification() {
        return notificationRepository.save(LeagueDemotionNotification.builder()
                .memberId(1L)
                .weekId(1L)
                .tier(LeagueTier.GOLD)
                .build());
    }
}
