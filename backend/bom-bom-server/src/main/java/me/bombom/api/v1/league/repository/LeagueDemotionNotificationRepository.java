package me.bombom.api.v1.league.repository;

import me.bombom.api.v1.league.domain.LeagueDemotionNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LeagueDemotionNotificationRepository extends JpaRepository<LeagueDemotionNotification, Long> {

    boolean existsByWeekId(Long weekId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            DELETE FROM LeagueDemotionNotification n
            WHERE n.memberId = :memberId
            """)
    void bulkDeleteAllByMemberId(@Param("memberId") Long memberId);
}
