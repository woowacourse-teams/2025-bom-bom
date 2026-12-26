package me.bombom.api.v1.league.repository;

import java.util.List;
import java.util.Optional;
import me.bombom.api.v1.league.domain.LeagueGroup;
import me.bombom.api.v1.league.domain.LeagueTier;
import me.bombom.api.v1.league.dto.LeagueGroupSize;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LeagueGroupRepository extends JpaRepository<LeagueGroup, Long> {

    List<LeagueGroup> findAllByWeekId(Long weekId);

    Optional<LeagueGroup> findByWeekIdAndTierAndGroupNo(
            Long weekId,
            LeagueTier tier,
            int groupNo
    );

    int countByWeekIdAndTier(Long weekId, LeagueTier tier);

    @Query("""
            SELECT new me.bombom.api.v1.league.dto.LeagueGroupSize(
                g.id,
                g.tier,
                g.groupNo,
                COUNT(m.id)
            )
            FROM LeagueGroup g
            LEFT JOIN LeagueMember m ON m.groupId = g.id
            WHERE g.weekId = :weekId
            GROUP BY g.id, g.tier, g.groupNo
            """)
    List<LeagueGroupSize> findGroupSizes(@Param("weekId") Long weekId);
}
