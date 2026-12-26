package me.bombom.api.v1.bomi.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import me.bombom.api.v1.bomi.domain.Bomi;
import me.bombom.api.v1.bomi.domain.BomiLook;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BomiRepository extends JpaRepository<Bomi, Long> {

    Optional<Bomi> findByMemberId(Long memberId);

    List<Bomi> findAllByMemberIdIn(Collection<Long> memberIds);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            DELETE FROM Bomi b
            WHERE b.memberId = :memberId
            """)
    void bulkDeleteAllByMemberId(@Param("memberId") Long memberId);

    default void upsert(Long memberId, BomiLook look, LocalDateTime now) {
        upsert(
                memberId,
                look.getPose().name(),
                look.getHairItemId(),
                look.getFaceItemId(),
                look.getTopItemId(),
                look.getBottomItemId(),
                look.getShoesItemId(),
                look.getHeadItemId(),
                look.getNeckItemId(),
                look.getBackItemId(),
                now
        );
    }

    /**
     * 같은 회원의 첫 저장이 동시에 와도 유니크 충돌 없이 처리되도록 uk_bomi_member_id 기준으로 upsert한다.
     * native query라 JPA auditing이 적용되지 않으므로 created_at, updated_at을 직접 채운다.
     */
    @Modifying(clearAutomatically = true)
    @Query(value = """
            INSERT INTO bomi (
                member_id, pose,
                hair_item_id, face_item_id, top_item_id, bottom_item_id, shoes_item_id,
                head_item_id, neck_item_id, back_item_id,
                created_at, updated_at
            )
            VALUES (
                :memberId, :pose,
                :hairItemId, :faceItemId, :topItemId, :bottomItemId, :shoesItemId,
                :headItemId, :neckItemId, :backItemId,
                :now, :now
            )
            ON DUPLICATE KEY UPDATE
                pose = :pose,
                hair_item_id = :hairItemId,
                face_item_id = :faceItemId,
                top_item_id = :topItemId,
                bottom_item_id = :bottomItemId,
                shoes_item_id = :shoesItemId,
                head_item_id = :headItemId,
                neck_item_id = :neckItemId,
                back_item_id = :backItemId,
                updated_at = :now
            """, nativeQuery = true)
    void upsert(
            @Param("memberId") Long memberId,
            @Param("pose") String pose,
            @Param("hairItemId") Long hairItemId,
            @Param("faceItemId") Long faceItemId,
            @Param("topItemId") Long topItemId,
            @Param("bottomItemId") Long bottomItemId,
            @Param("shoesItemId") Long shoesItemId,
            @Param("headItemId") Long headItemId,
            @Param("neckItemId") Long neckItemId,
            @Param("backItemId") Long backItemId,
            @Param("now") LocalDateTime now
    );
}
