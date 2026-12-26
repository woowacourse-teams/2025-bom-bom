package me.bombom.api.v1.reading.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import me.bombom.api.v1.common.BaseEntity;

/**
 * 하루를 마친 독서왕 순위. 다음 날 순위가 몇 계단 오르내렸는지 견주는 데만 쓴다.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        uniqueConstraints = @UniqueConstraint(
                name = "uk_daily_reading_rank_type_date_member",
                columnNames = {"ranking_type", "ranked_date", "member_id"}
        )
)
public class DailyReadingRank extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private ReadingRankingType rankingType;

    // 이 순위로 하루를 마친 날
    @Column(nullable = false)
    private LocalDate rankedDate;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false)
    private long rankOrder;

    @Builder
    public DailyReadingRank(
            Long id,
            @NonNull ReadingRankingType rankingType,
            @NonNull LocalDate rankedDate,
            @NonNull Long memberId,
            long rankOrder
    ) {
        this.id = id;
        this.rankingType = rankingType;
        this.rankedDate = rankedDate;
        this.memberId = memberId;
        this.rankOrder = rankOrder;
    }
}
