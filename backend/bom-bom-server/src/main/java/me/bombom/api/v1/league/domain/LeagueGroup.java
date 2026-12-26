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
 * 한 주 동안 함께 겨루는 조. 단계 안에서 1조부터 번호를 매긴다.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "uk_league_group_week_tier_no", columnNames = {"week_id", "tier", "group_no"})
})
public class LeagueGroup extends BaseEntity {

    public static final int CAPACITY = 20;
    public static final int FIRST_GROUP_NO = 1;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long weekId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LeagueTier tier;

    @Column(nullable = false)
    private int groupNo;

    @Builder
    public LeagueGroup(
            Long id,
            @NonNull Long weekId,
            @NonNull LeagueTier tier,
            int groupNo
    ) {
        this.id = id;
        this.weekId = weekId;
        this.tier = tier;
        this.groupNo = groupNo;
    }
}
