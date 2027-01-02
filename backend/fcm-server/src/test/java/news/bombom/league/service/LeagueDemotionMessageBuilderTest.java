package news.bombom.league.service;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

import news.bombom.league.domain.LeagueDemotionNotification;
import news.bombom.league.domain.LeagueTier;
import news.bombom.notification.domain.MemberFcmToken;
import news.bombom.notification.domain.NotificationCategory;
import news.bombom.notification.domain.NotificationPayloadType;
import news.bombom.notification.dto.NotificationMessage;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.util.ReflectionTestUtils;

class LeagueDemotionMessageBuilderTest {

    private final LeagueDemotionMessageBuilder builder = new LeagueDemotionMessageBuilder();

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "GOLD     | 오늘 하나만 읽으면 주 3일 보너스 50 XP, 골드를 지켜요.",
            "PLATINUM | 오늘 하나만 읽으면 주 3일 보너스 50 XP, 플래티넘을 지켜요.",
            "AURORA   | 오늘 하나만 읽으면 주 3일 보너스 50 XP, 오로라를 지켜요."
    })
    void 지키려는_단계를_넣어_메시지를_만든다(LeagueTier tier, String content) {
        LeagueDemotionNotification notification = LeagueDemotionNotification.builder()
                .memberId(1L)
                .weekId(1L)
                .tier(tier)
                .build();
        ReflectionTestUtils.setField(notification, "id", 1024L);
        MemberFcmToken token = MemberFcmToken.builder()
                .memberId(1L)
                .deviceUuid("device-uuid")
                .fcmToken("fcm-token-value")
                .isNotificationEnabled(true)
                .build();

        NotificationMessage result = builder.build(notification, token);

        assertSoftly(softly -> {
            softly.assertThat(result.getContent()).isEqualTo(content);
            softly.assertThat(result.getCategory()).isEqualTo(NotificationCategory.LEAGUE_DEMOTION);
            softly.assertThat(result.getData())
                    .containsEntry("notificationType", NotificationPayloadType.LEAGUE_DEMOTION)
                    .containsEntry("notificationId", "1024")
                    .containsEntry("category", "LEAGUE_DEMOTION");
        });
    }
}
