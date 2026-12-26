package news.bombom.notification.repository;

import java.util.List;
import java.util.Optional;
import news.bombom.notification.domain.MemberNotificationSetting;
import news.bombom.notification.domain.NotificationCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MemberNotificationSettingRepository extends JpaRepository<MemberNotificationSetting, Long> {

    List<MemberNotificationSetting> findAllByMemberId(Long memberId);

    Optional<MemberNotificationSetting> findByMemberIdAndCategory(Long memberId, NotificationCategory category);

    boolean existsByMemberIdAndCategory(Long memberId, NotificationCategory category);

    /**
     * 토큰을 가진 회원 중 해당 카테고리 수신에 동의한 회원 수. 설정 row가 없으면 카테고리 기본값을 따른다.
     */
    default long countConsentingMembers(NotificationCategory category) {
        return countConsentingMembers(category, category.getDefaultSetting());
    }

    @Query("SELECT COUNT(DISTINCT t.memberId) FROM MemberFcmToken t"
            + " WHERE EXISTS (SELECT 1 FROM MemberNotificationSetting s"
            + "   WHERE s.memberId = t.memberId AND s.category = :category AND s.isEnabled = true)"
            + " OR (:defaultSetting = true AND NOT EXISTS (SELECT 1 FROM MemberNotificationSetting s2"
            + "   WHERE s2.memberId = t.memberId AND s2.category = :category))")
    long countConsentingMembers(
            @Param("category") NotificationCategory category,
            @Param("defaultSetting") boolean defaultSetting
    );
}
