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

    /**
     * DB에 오로라의 두 이름이 섞여 있는 동안에는 단계를 조건으로 걸면 한쪽만 찾으므로 읽은 뒤에 거른다. 한 주의 조는 수십 개다.
     */
    default List<LeagueGroup> findAllByWeekIdAndTier(Long weekId, LeagueTier tier) {
        return findAllByWeekId(weekId)
                .stream()
                .filter(group -> group.getTier() == tier)
                .toList();
    }

    default Optional<LeagueGroup> findByWeekIdAndTierAndGroupNo(
            Long weekId,
            LeagueTier tier,
            int groupNo
    ) {
        return findAllByWeekIdAndTier(weekId, tier)
                .stream()
                .filter(group -> group.getGroupNo() == groupNo)
                .findFirst();
    }

    default int countByWeekIdAndTier(Long weekId, LeagueTier tier) {
        return findAllByWeekIdAndTier(weekId, tier).size();
    }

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
