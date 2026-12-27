package me.bombom.api.v1.challenge.repository;

import java.time.LocalDate;
import java.util.List;
import me.bombom.api.v1.challenge.domain.ChallengeDailyResult;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChallengeDailyResultRepository extends JpaRepository<ChallengeDailyResult, Long> {

    @Query("""
            SELECT COUNT(DISTINCT r.date)
            FROM ChallengeDailyResult r
            WHERE r.participantId IN :participantIds
              AND r.date BETWEEN :start AND :end
              AND r.status = me.bombom.api.v1.challenge.domain.ChallengeDailyStatus.COMPLETE
            """)
    int countAttendanceDays(
            @Param("participantIds") List<Long> participantIds,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );

    boolean existsByParticipantIdAndDate(Long participantId, LocalDate date);

    List<ChallengeDailyResult> findByParticipantIdOrderByDateDesc(Long participantId, Pageable pageable);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            DELETE FROM ChallengeDailyResult cdr
            WHERE cdr.participantId IN :participantIds
            """)
    void bulkDeleteAllByParticipantIdIn(@Param("participantIds") List<Long> participantIds);
}
