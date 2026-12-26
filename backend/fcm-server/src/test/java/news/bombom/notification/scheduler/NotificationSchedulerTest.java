package news.bombom.notification.scheduler;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import news.bombom.article.service.ArticleArrivalNotificationProcessor;
import news.bombom.challenge.service.ChallengeStartNotificationProcessor;
import news.bombom.challenge.service.ChallengeTodoReminderNotificationProcessor;
import news.bombom.inquiry.service.InquiryMessageArrivalNotificationProcessor;
import news.bombom.league.service.LeagueDemotionNotificationProcessor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("통합 알림 스케줄러 테스트")
class NotificationSchedulerTest {

    @Mock
    private ArticleArrivalNotificationProcessor articleProcessor;

    @Mock
    private ChallengeTodoReminderNotificationProcessor challengeProcessor;

    @Mock
    private ChallengeStartNotificationProcessor challengeStartProcessor;

    @Mock
    private InquiryMessageArrivalNotificationProcessor inquiryMessageArrivalProcessor;

    @Mock
    private LeagueDemotionNotificationProcessor leagueDemotionProcessor;

    @InjectMocks
    private NotificationScheduler notificationScheduler;

    @Test
    @DisplayName("아티클 재시도 스케줄이 아티클 Processor를 호출한다")
    void processPendingNotifications_DelegatesToArticleProcessor() {
        notificationScheduler.processPendingNotifications();

        verify(articleProcessor, times(1)).processPendingNotifications(org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("챌린지 1차 스케줄이 챌린지 Processor를 호출한다")
    void processChallengeTodoReminderNotificationsFirst_DelegatesToChallengeProcessor() {
        notificationScheduler.processChallengeTodoReminderNotificationsFirst();

        verify(challengeProcessor, times(1)).processPendingNotifications(org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("챌린지 2차 스케줄이 챌린지 Processor를 호출한다")
    void processChallengeTodoReminderNotificationsSecond_DelegatesToChallengeProcessor() {
        notificationScheduler.processChallengeTodoReminderNotificationsSecond();

        verify(challengeProcessor, times(1)).processPendingNotifications(org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("챌린지 시작 알림 스케줄이 챌린지 시작 Processor를 호출한다")
    void processChallengeStartNotifications_DelegatesToChallengeStartProcessor() {
        notificationScheduler.processChallengeStartNotifications();

        verify(challengeStartProcessor, times(1)).processPendingNotifications(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void 일요일_리그_강등_알림_스케줄이_리그_강등_알림_Processor를_호출한다() {
        notificationScheduler.processLeagueDemotionNotifications();

        verify(leagueDemotionProcessor, times(1)).processPendingNotifications(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void 평일_문의_답변_알림_스케줄이_문의_답변_알림_Processor를_호출한다() {
        notificationScheduler.processInquiryMessageArrivalNotificationsOnWeekday();

        verify(inquiryMessageArrivalProcessor, times(1)).processPendingNotifications(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void 주말_문의_답변_알림_스케줄이_문의_답변_알림_Processor를_호출한다() {
        notificationScheduler.processInquiryMessageArrivalNotificationsOnWeekend();

        verify(inquiryMessageArrivalProcessor, times(1)).processPendingNotifications(org.mockito.ArgumentMatchers.any());
    }
}
