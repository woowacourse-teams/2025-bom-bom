package news.bombom.league.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import news.bombom.notification.domain.Notification;
import news.bombom.notification.domain.NotificationStatus;

/**
 * 일요일 저녁, 오늘 하나만 읽으면 강등을 피하는 회원에게 보내는 알림. 대상은 API 서버가 골라 적재한다.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LeagueDemotionNotification extends Notification {

    private static final int MAX_RETRY_ATTEMPTS = 1;

    @Column(nullable = false)
    private Long weekId;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private LeagueTier tier;

    @Builder
    public LeagueDemotionNotification(
            @NonNull Long memberId,
            @NonNull Long weekId,
            @NonNull LeagueTier tier,
            NotificationStatus status,
            int attempts,
            LocalDateTime nextRetryAt,
            String lastError
    ) {
        super(memberId, status, attempts, nextRetryAt, lastError);
        this.weekId = weekId;
        this.tier = tier;
    }

    @Override
    public boolean shouldRetry() {
        return this.attempts < MAX_RETRY_ATTEMPTS;
    }
}
