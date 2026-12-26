package news.bombom.notification.repository;

import static org.assertj.core.api.Assertions.assertThat;

import news.bombom.notification.domain.MemberFcmToken;
import news.bombom.notification.domain.MemberNotificationSetting;
import news.bombom.notification.domain.NotificationCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("회원 알림 설정 Repository 테스트")
class MemberNotificationSettingRepositoryTest {

    private static final long MEMBER_WITH_TWO_DEVICES = 1L;
    private static final long MEMBER_TURNED_OFF = 2L;
    private static final long MEMBER_WITHOUT_SETTING = 3L;
    private static final long MEMBER_WITHOUT_TOKEN = 4L;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private MemberNotificationSettingRepository settingRepository;

    @BeforeEach
    void setUp() {
        persistToken(MEMBER_WITH_TWO_DEVICES, "device-1a");
        persistToken(MEMBER_WITH_TWO_DEVICES, "device-1b");
        persistToken(MEMBER_TURNED_OFF, "device-2");
        persistToken(MEMBER_WITHOUT_SETTING, "device-3");

        persistSetting(MEMBER_WITH_TWO_DEVICES, NotificationCategory.ARTICLE, true);
        persistSetting(MEMBER_WITH_TWO_DEVICES, NotificationCategory.EVENT, true);
        persistSetting(MEMBER_TURNED_OFF, NotificationCategory.ARTICLE, false);
        persistSetting(MEMBER_TURNED_OFF, NotificationCategory.EVENT, false);
        persistSetting(MEMBER_WITHOUT_TOKEN, NotificationCategory.ARTICLE, true);
        persistSetting(MEMBER_WITHOUT_TOKEN, NotificationCategory.EVENT, true);
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void 기본값이_켜짐인_카테고리는_설정이_없는_토큰_보유_회원도_동의_회원으로_센다() {
        long count = settingRepository.countConsentingMembers(NotificationCategory.ARTICLE);

        assertThat(count).isEqualTo(2L);
    }

    @Test
    void 기본값이_꺼짐인_카테고리는_켜_둔_토큰_보유_회원만_센다() {
        long count = settingRepository.countConsentingMembers(NotificationCategory.EVENT);

        assertThat(count).isEqualTo(1L);
    }

    private void persistToken(long memberId, String deviceUuid) {
        entityManager.persist(MemberFcmToken.builder()
                .memberId(memberId)
                .deviceUuid(deviceUuid)
                .fcmToken("token-" + deviceUuid)
                .isNotificationEnabled(true)
                .build());
    }

    private void persistSetting(long memberId, NotificationCategory category, boolean enabled) {
        entityManager.persist(MemberNotificationSetting.builder()
                .memberId(memberId)
                .category(category)
                .isEnabled(enabled)
                .build());
    }
}
