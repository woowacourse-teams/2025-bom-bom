package me.bombom.api.v1.league.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import me.bombom.api.v1.common.BaseEntity;

/**
 * 회원 한 명의 한 주 리그 기록. XP를 받는 규칙은 {@link LeagueXp}에 있다.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "uk_league_member_week_member", columnNames = {"week_id", "member_id"})
})
public class LeagueMember extends BaseEntity {

    /**
     * 조 안의 순위를 정하는 하나뿐인 기준. XP가 높은 순, 같으면 읽은 날이 많은 순, 그래도 같으면 그 XP에 먼저 도달한 순이다.
     */
    public static final Comparator<LeagueMember> RANK_ORDER = Comparator
            .comparing(LeagueMember::getScore, Comparator.reverseOrder())
            .thenComparing(LeagueMember::countReadDays, Comparator.reverseOrder())
            .thenComparing(LeagueMember::getReachedAt)
            .thenComparing(LeagueMember::getId);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long weekId;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false)
    private Long groupId;

    // 이번 주 XP. 꾸준함 보너스를 받고 시작한다
    @Column(nullable = false)
    private int score;

    @Column(nullable = false)
    private int readCount;

    @Column(nullable = false, columnDefinition = "CHAR(7)")
    private String dailyReadCounts = WeeklyReadCounts.empty().value();

    // 접속한 요일 비트. 월=1, 화=2 … 일=64
    @Column(nullable = false)
    private int visitMask;

    // 현재 XP에 도달한 시각
    @Column(nullable = false)
    private LocalDateTime reachedAt;

    // 마감할 때 확정한 순위. 그 전에는 조회할 때 정렬해서 구한다
    private Integer finalRank;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private LeagueResult result;

    // 지난주 결과 화면을 확인한 시각
    private LocalDateTime resultCheckedAt;

    @Builder
    public LeagueMember(
            Long id,
            @NonNull Long weekId,
            @NonNull Long memberId,
            @NonNull Long groupId,
            int score,
            @NonNull LocalDateTime reachedAt
    ) {
        this.id = id;
        this.weekId = weekId;
        this.memberId = memberId;
        this.groupId = groupId;
        this.score = score;
        this.reachedAt = reachedAt;
    }

    /**
     * 요일마다 하나씩 두는 비트. 접속 XP를 하루 한 번만 주는 데 쓴다.
     */
    public static int visitBitOf(@NonNull DayOfWeek dayOfWeek) {
        return 1 << dayOfWeek.ordinal();
    }

    /**
     * 읽으려면 접속해야 하므로 그날 접속 XP가 아직 없으면 함께 준다.
     */
    public void read(@NonNull LocalDateTime readAt, boolean arrivalDay) {
        visit(readAt);
        DayOfWeek dayOfWeek = readAt.getDayOfWeek();
        WeeklyReadCounts readCounts = WeeklyReadCounts.of(dailyReadCounts).increase(dayOfWeek);
        int readOrderOfDay = readCounts.on(dayOfWeek);
        this.dailyReadCounts = readCounts.value();
        this.readCount++;
        gain(LeagueXp.ofRead(readOrderOfDay, arrivalDay), readAt);
        if (readOrderOfDay == 1) {
            gain(LeagueXp.ofReadDays(countReadDays()), readAt);
        }
    }

    public void visit(@NonNull LocalDateTime visitedAt) {
        int visitBit = visitBitOf(visitedAt.getDayOfWeek());
        if ((visitMask & visitBit) != 0) {
            return;
        }
        this.visitMask |= visitBit;
        gain(LeagueXp.VISIT, visitedAt);
    }

    public void close(int finalRank, @NonNull LeagueResult result) {
        this.finalRank = finalRank;
        this.result = result;
    }

    public void checkResult(@NonNull LocalDateTime now) {
        if (resultCheckedAt == null) {
            this.resultCheckedAt = now;
        }
    }

    public boolean hasUncheckedResult() {
        return result != null && resultCheckedAt == null;
    }

    public boolean hasRead() {
        return readCount > 0;
    }

    public List<DayOfWeek> getReadDays() {
        return WeeklyReadCounts.of(dailyReadCounts).readDays();
    }

    public int countReadDays() {
        return getReadDays().size();
    }

    private void gain(int xp, LocalDateTime gainedAt) {
        if (xp == 0) {
            return;
        }
        this.score += xp;
        if (gainedAt.isAfter(reachedAt)) {
            this.reachedAt = gainedAt;
        }
    }
}
