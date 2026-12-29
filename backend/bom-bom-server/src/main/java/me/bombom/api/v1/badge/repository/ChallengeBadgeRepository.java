package me.bombom.api.v1.badge.repository;

import java.util.Collection;
import java.util.List;
import me.bombom.api.v1.badge.domain.ChallengeBadge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChallengeBadgeRepository extends JpaRepository<ChallengeBadge, Long> {

    boolean existsByMemberIdAndChallengeId(Long memberId, Long challengeId);

    @Query("""
            SELECT b.memberId FROM ChallengeBadge b
            WHERE b.memberId IN :memberIds
            GROUP BY b.memberId
            HAVING COUNT(b) >= :threshold
            """)
    List<Long> findMemberIdsWithBadgeCountAtLeast(
            @Param("memberIds") Collection<Long> memberIds,
            @Param("threshold") long threshold
    );
}
