package me.bombom.api.v1.reading.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import me.bombom.api.v1.reading.domain.ContinueReadingRealtime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContinueReadingRealtimeRepository extends JpaRepository<ContinueReadingRealtime, Long> {

    Optional<ContinueReadingRealtime> findByMemberId(Long memberId);

    void deleteByMemberId(Long memberId);

    @Query("""
            SELECT c.memberId FROM ContinueReadingRealtime c
            WHERE c.memberId IN :memberIds AND c.maxDayCount >= :threshold
            """)
    List<Long> findMemberIdsWithMaxDayCountAtLeast(
            @Param("memberIds") Collection<Long> memberIds,
            @Param("threshold") int threshold
    );
}
