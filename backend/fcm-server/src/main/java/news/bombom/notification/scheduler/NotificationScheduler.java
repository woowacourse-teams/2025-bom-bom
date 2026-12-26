package news.bombom.notification.scheduler;

import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import news.bombom.article.service.ArticleArrivalNotificationProcessor;
import news.bombom.challenge.service.ChallengeStartNotificationProcessor;
import news.bombom.challenge.service.ChallengeTodoReminderNotificationProcessor;
import news.bombom.inquiry.service.InquiryMessageArrivalNotificationProcessor;
import news.bombom.league.service.LeagueDemotionNotificationProcessor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationScheduler {

    private final ArticleArrivalNotificationProcessor articleProcessor;
    private final ChallengeTodoReminderNotificationProcessor challengeProcessor;
    private final ChallengeStartNotificationProcessor challengeStartProcessor;
    private final InquiryMessageArrivalNotificationProcessor inquiryMessageArrivalProcessor;
    private final LeagueDemotionNotificationProcessor leagueDemotionProcessor;

    @Scheduled(fixedDelay = 30000)
    public void processPendingNotifications() {
        LocalDateTime now = LocalDateTime.now();
        log.info("아티클 재시도 Processor 실행");

        try {
            articleProcessor.processPendingNotifications(now);
        } catch (Exception e) {
            log.error("Processor 실행 중 오류 발생: type={}", articleProcessor.type(), e);
        }
    }

    @Scheduled(cron = "${notification.schedule.challenge-todo-reminder.first-cron}", zone = "Asia/Seoul")
    public void processChallengeTodoReminderNotificationsFirst() {
        LocalDateTime now = LocalDateTime.now();
        log.info("챌린지 TODO 리마인더 Processor 실행(1차)");

        try {
            challengeProcessor.processPendingNotifications(now);
        } catch (Exception e) {
            log.error("Processor 실행 중 오류 발생: type={}", challengeProcessor.type(), e);
        }
    }

    @Scheduled(cron = "${notification.schedule.challenge-todo-reminder.second-cron}", zone = "Asia/Seoul")
    public void processChallengeTodoReminderNotificationsSecond() {
        LocalDateTime now = LocalDateTime.now();
        log.info("챌린지 TODO 리마인더 Processor 실행(2차)");

        try {
            challengeProcessor.processPendingNotifications(now);
        } catch (Exception e) {
            log.error("Processor 실행 중 오류 발생: type={}", challengeProcessor.type(), e);
        }
    }

    @Scheduled(cron = "0 0 8 * * *", zone = "Asia/Seoul")
    public void processChallengeStartNotifications() {
        LocalDateTime now = LocalDateTime.now();
        log.info("챌린지 시작 알림 Processor 실행");

        try {
            challengeStartProcessor.processPendingNotifications(now);
        } catch (Exception e) {
            log.error("Processor 실행 중 오류 발생: type={}", challengeStartProcessor.type(), e);
        }
    }

    @Scheduled(cron = "0 0 19 * * SUN", zone = "Asia/Seoul")
    public void processLeagueDemotionNotifications() {
        LocalDateTime now = LocalDateTime.now();
        log.info("리그 강등 알림 Processor 실행");
        try {
            leagueDemotionProcessor.processPendingNotifications(now);
        } catch (Exception e) {
            log.error("Processor 실행 중 오류 발생: type={}", leagueDemotionProcessor.type(), e);
        }
    }

    @Scheduled(cron = "0/10 * 8-21 * * MON-FRI", zone = "Asia/Seoul")
    public void processInquiryMessageArrivalNotificationsOnWeekday() {
        processInquiryMessageArrivalNotifications();
    }

    @Scheduled(cron = "0/10 * 12-21 * * SAT,SUN", zone = "Asia/Seoul")
    public void processInquiryMessageArrivalNotificationsOnWeekend() {
        processInquiryMessageArrivalNotifications();
    }

    private void processInquiryMessageArrivalNotifications() {
        LocalDateTime now = LocalDateTime.now();
        log.info("문의 답변 알림 Processor 실행");

        try {
            inquiryMessageArrivalProcessor.processPendingNotifications(now);
        } catch (Exception e) {
            log.error("Processor 실행 중 오류 발생: type={}", inquiryMessageArrivalProcessor.type(), e);
        }
    }
}
