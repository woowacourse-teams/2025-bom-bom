package me.bombom.api.v1.league.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import me.bombom.api.v1.challenge.domain.notification.NotificationStatus;
import me.bombom.api.v1.common.BaseEntity;

/**
 * 오늘 하나만 읽으면 강등을 피한다고 알리는 푸시 한 건. 보내고 상태를 바꾸는 일은 푸시 서버가 한다.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_league_demotion_notification_week_member",
                columnNames = {"week_id", "member_id"}
        )
})
public class LeagueDemotionNotification extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long weekId;

    @Column(nullable = false)
    private Long memberId;

    // 지키려는 단계
    @Column(nullable = false, length = 20)
    @Convert(converter = LeagueTierAttributeConverter.class)
    private LeagueTier tier;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private NotificationStatus status;

    @Column(nullable = false)
    private int attempts;

    private LocalDateTime nextRetryAt;

    @Column(length = 1024)
    private String lastError;

    @Builder
    public LeagueDemotionNotification(
            Long id,
            @NonNull Long weekId,
            @NonNull Long memberId,
            @NonNull LeagueTier tier,
            @NonNull NotificationStatus status
    ) {
        this.id = id;
        this.weekId = weekId;
        this.memberId = memberId;
        this.tier = tier;
        this.status = status;
    }

    public static LeagueDemotionNotification createPending(@NonNull LeagueMember leagueMember, @NonNull LeagueTier tier) {
        return LeagueDemotionNotification.builder()
                .weekId(leagueMember.getWeekId())
                .memberId(leagueMember.getMemberId())
                .tier(tier)
                .status(NotificationStatus.PENDING)
                .build();
    }
}
