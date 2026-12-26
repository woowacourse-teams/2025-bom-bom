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

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT w
            FROM LeagueWeek w
            WHERE w.id = :weekId
            """)
    Optional<LeagueWeek> findByIdForUpdate(@Param("weekId") Long weekId);
}
