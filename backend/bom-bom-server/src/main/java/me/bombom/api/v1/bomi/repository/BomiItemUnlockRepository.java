package me.bombom.api.v1.bomi.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import me.bombom.api.v1.bomi.domain.BomiItemUnlock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BomiItemUnlockRepository extends JpaRepository<BomiItemUnlock, Long> {

    /**
     * 이미 열린 회원은 유니크 키로 건너뛴다. 탈퇴 등으로 없는 회원 id가 섞여도 member에 있는 회원만 넣는다.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            INSERT IGNORE INTO bomi_item_unlock (member_id, item_id, created_at, updated_at)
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
            DELETE FROM BomiItemUnlock u
            WHERE u.memberId = :memberId
            """)
    void bulkDeleteAllByMemberId(@Param("memberId") Long memberId);
}
