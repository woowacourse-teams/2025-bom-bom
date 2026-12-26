package me.bombom.api.v1.league.repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.Optional;
import me.bombom.api.v1.league.domain.LeagueWeek;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LeagueWeekRepository extends JpaRepository<LeagueWeek, Long> {

    boolean existsByStartDate(LocalDate startDate);

    Optional<LeagueWeek> findByStartDate(LocalDate startDate);

    Optional<LeagueWeek> findTopByOrderByStartDateDesc();

    Optional<LeagueWeek> findTopBySettledAtIsNotNullOrderByStartDateDesc();

    /**
     * 다른 트랜잭션이 이 주를 저장하고 아직 커밋하지 않았으면 커밋될 때까지 기다린다.
     */
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("""
            SELECT w
            FROM LeagueWeek w
            WHERE w.startDate = :startDate
            """)
    Optional<LeagueWeek> findByStartDateForShare(@Param("startDate") LocalDate startDate);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT w
            FROM LeagueWeek w
            WHERE w.id = :weekId
            """)
    Optional<LeagueWeek> findByIdForUpdate(@Param("weekId") Long weekId);
}
