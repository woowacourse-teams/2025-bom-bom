package news.bombom.league.service;

import java.util.Map;
import news.bombom.league.domain.LeagueDemotionNotification;
import news.bombom.notification.domain.MemberFcmToken;
import news.bombom.notification.domain.Notification;
import news.bombom.notification.domain.NotificationCategory;
import news.bombom.notification.domain.NotificationPayloadType;
import news.bombom.notification.domain.NotificationType;
import news.bombom.notification.dto.NotificationMessage;
import news.bombom.notification.service.NotificationMessageBuilder;
import org.springframework.stereotype.Component;

@Component
public class LeagueDemotionMessageBuilder implements NotificationMessageBuilder {

    @Override
    public boolean supports(Notification notification) {
        return notification instanceof LeagueDemotionNotification;
    }

    @Override
    public NotificationCategory getCategory() {
        return NotificationCategory.LEAGUE_DEMOTION;
    }

    @Override
    public NotificationMessage build(Notification notification, MemberFcmToken token) {
        LeagueDemotionNotification leagueNotification = (LeagueDemotionNotification) notification;
        String content = "오늘 하나만 읽으면 주 3일 보너스 50 XP, "
                + leagueNotification.getTier().getNameWithObjectParticle() + " 지켜요.";

        return NotificationMessage.builder()
                .recipient(token.getFcmToken())
                .title("이번 주 리그가 오늘 밤 12시에 끝나요")
                .content(content)
                .type(NotificationType.FCM)
                .category(NotificationCategory.LEAGUE_DEMOTION)
                .data(Map.of(
                        "notificationType", NotificationPayloadType.LEAGUE_DEMOTION,
                        "notificationId", String.valueOf(leagueNotification.getId()),
                        "category", NotificationCategory.LEAGUE_DEMOTION.name()
                ))
                .build();
    }
}
