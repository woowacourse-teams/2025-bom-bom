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
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import me.bombom.api.v1.common.BaseEntity;

/**
 * 회원이 지금 속한 단계와 꾸준함. 주를 마감할 때만 바뀌므로 한 주 동안은 시작할 때의 값 그대로다.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "uk_member_league_member", columnNames = "member_id")
})
public class MemberLeague extends BaseEntity {

    private static final int MAX_IDLE_WEEKS = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long memberId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LeagueTier tier;

    // 하나도 읽지 않고 연속으로 지나간 주 수
    @Column(nullable = false)
    private int idleWeeks;

    // 주 3일 이상 읽기를 연속으로 이어 온 주 수
    @Column(nullable = false)
    private int keepWeeks;

    @Builder
    public MemberLeague(
            Long id,
            @NonNull Long memberId,
            @NonNull LeagueTier tier,
            int idleWeeks,
            int keepWeeks
    ) {
        this.id = id;
        this.memberId = memberId;
        this.tier = tier;
        this.idleWeeks = idleWeeks;
        this.keepWeeks = keepWeeks;
    }

    /**
     * 처음 읽었거나 쉬다가 돌아온 회원은 새싹에서 시작한다.
     */
    public static MemberLeague join(@NonNull Long memberId) {
        return MemberLeague.builder()
                .memberId(memberId)
                .tier(LeagueTier.SPROUT)
                .build();
    }

    public void closeWeek(@NonNull LeagueMember leagueMember) {
        this.tier = leagueMember.getResult().nextTier(tier);
        this.idleWeeks = leagueMember.hasRead() ? 0 : idleWeeks + 1;
        this.keepWeeks = leagueMember.countReadDays() >= LeagueXp.KEEP_READ_DAYS ? keepWeeks + 1 : 0;
    }

    /**
     * 2주 연속 하나도 읽지 않아 리그에서 빠져야 하는지.
     */
    public boolean isDropped() {
        return idleWeeks >= MAX_IDLE_WEEKS;
    }

    public int getKeepBonus() {
        return LeagueXp.ofKeepWeeks(keepWeeks);
    }
}
