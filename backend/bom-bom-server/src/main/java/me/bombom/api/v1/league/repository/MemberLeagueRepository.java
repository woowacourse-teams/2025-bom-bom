package me.bombom.api.v1.league.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import me.bombom.api.v1.league.domain.MemberLeague;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MemberLeagueRepository extends JpaRepository<MemberLeague, Long> {

    Optional<MemberLeague> findByMemberId(Long memberId);

    List<MemberLeague> findAllByMemberIdIn(Collection<Long> memberIds);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            DELETE FROM MemberLeague l
            WHERE l.memberId = :memberId
            """)
    void bulkDeleteByMemberId(@Param("memberId") Long memberId);
}
