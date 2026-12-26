package me.bombom.api.v1.league.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import me.bombom.api.v1.common.BaseEntity;

/**
 * 리그가 열리는 한 주. 월요일 0시에 시작해 일요일 24시에 끝난다.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "uk_league_week_start_date", columnNames = "start_date")
})
public class LeagueWeek extends BaseEntity {

    private static final int LAST_DAY_OFFSET = 6;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate startDate;

    // 주를 연 시각. 이 시각 전의 읽기는 조를 편성하면서 한 번에 반영한다
    @Column(nullable = false)
    private LocalDateTime openedAt;

    // 결과를 확정한 시각. 채워지면 XP를 더 받지 않는다
    private LocalDateTime settledAt;

    @Builder
    public LeagueWeek(
            Long id,
            @NonNull LocalDate startDate,
            @NonNull LocalDateTime openedAt,
            LocalDateTime settledAt
    ) {
        this.id = id;
        this.startDate = startDate;
        this.openedAt = openedAt;
        this.settledAt = settledAt;
    }

    public static LeagueWeek open(@NonNull LocalDateTime now) {
        return LeagueWeek.builder()
                .startDate(startDateOf(now.toLocalDate()))
                .openedAt(now)
                .build();
    }

    public static LocalDate startDateOf(@NonNull LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    public static LocalDate endDateOf(@NonNull LocalDate startDate) {
        return startDate.plusDays(LAST_DAY_OFFSET);
    }

    public LocalDate getEndDate() {
        return endDateOf(startDate);
    }

    /**
     * 오늘을 뺀 남은 날 수. 일요일이면 0이다. 다음 주를 아직 열지 못해 끝난 주를 보여 줄 때도 0이다.
     */
    public int countDaysLeft(@NonNull LocalDate today) {
        return (int) Math.max(0, ChronoUnit.DAYS.between(today, getEndDate()));
    }

    /**
     * 조를 편성하기 전의 읽기는 편성하면서 이미 반영했으므로 다시 받지 않는다.
     */
    public boolean accepts(@NonNull LocalDateTime readAt) {
        return settledAt == null && !readAt.isBefore(openedAt);
    }

    public void changeOpenedAt(@NonNull LocalDateTime openedAt) {
        this.openedAt = openedAt;
    }

    public void settle(@NonNull LocalDateTime now) {
        this.settledAt = now;
    }
}
