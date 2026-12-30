package me.bombom.api.v1.bomi.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import me.bombom.api.v1.bomi.domain.BomiItemOwnership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BomiItemOwnershipRepository extends JpaRepository<BomiItemOwnership, Long> {

    List<BomiItemOwnership> findAllByMemberId(Long memberId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            INSERT IGNORE INTO bomi_item_ownership (member_id, item_id, created_at, updated_at)
            SELECT m.id, :itemId, :now, :now FROM member m
            WHERE m.id IN (:memberIds)
            """, nativeQuery = true)
    int insertIgnore(
            @Param("itemId") Long itemId,
            @Param("memberIds") Collection<Long> memberIds,
            @Param("now") LocalDateTime now
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            DELETE FROM BomiItemOwnership o
            WHERE o.memberId = :memberId
            """)
    void bulkDeleteAllByMemberId(@Param("memberId") Long memberId);

    @Query("""
            SELECT o.itemId FROM BomiItemOwnership o
            JOIN BomiItem i ON i.id = o.itemId
            WHERE o.memberId = :memberId AND o.acknowledgedAt IS NULL AND i.isVisible = true
            ORDER BY o.itemId
            """)
    List<Long> findNewVisibleItemIds(@Param("memberId") Long memberId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE BomiItemOwnership o SET o.acknowledgedAt = :now
            WHERE o.memberId = :memberId AND o.itemId IN :itemIds AND o.acknowledgedAt IS NULL
            """)
    void markChecked(
            @Param("memberId") Long memberId,
            @Param("itemIds") Collection<Long> itemIds,
            @Param("now") LocalDateTime now
    );
}
