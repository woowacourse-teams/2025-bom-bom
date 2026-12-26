package me.bombom.api.v1.newsletter.domain;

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

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        uniqueConstraints = @UniqueConstraint(
                name = "uk_newsletter_ranking_date_sort_age_newsletter",
                columnNames = {"ranked_date", "sort_type", "age_group", "newsletter_id"}
        )
)
public class NewsletterRanking extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate rankedDate;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private NewsletterRankingSort sortType;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private NewsletterRankingAgeGroup ageGroup;

    @Column(nullable = false)
    private Long newsletterId;

    @Column(nullable = false)
    private int rankOrder;

    @Builder
    public NewsletterRanking(
            Long id,
            @NonNull LocalDate rankedDate,
            @NonNull NewsletterRankingSort sortType,
            @NonNull NewsletterRankingAgeGroup ageGroup,
            @NonNull Long newsletterId,
            int rankOrder
    ) {
        this.id = id;
        this.rankedDate = rankedDate;
        this.sortType = sortType;
        this.ageGroup = ageGroup;
        this.newsletterId = newsletterId;
        this.rankOrder = rankOrder;
    }
}
