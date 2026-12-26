package news.bombom.league.repository;

import java.time.LocalDateTime;
import java.util.List;
import news.bombom.league.domain.LeagueDemotionNotification;
import news.bombom.notification.domain.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeagueDemotionNotificationRepository extends JpaRepository<LeagueDemotionNotification, Long> {

    List<LeagueDemotionNotification> findAllByStatusAndCreatedAtGreaterThanEqual(
            NotificationStatus status,
            LocalDateTime createdAt
    );
}
