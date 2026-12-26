package me.bombom.api.v1.newsletter.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
 * 하루에 배달된 글 수. 글은 나중에 지워지므로 그날그날 세어 두고 열독률의 분모로 쓴다.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        uniqueConstraints = @UniqueConstraint(
                name = "uk_newsletter_daily_receipt_date_newsletter_year",
                columnNames = {"arrived_date", "newsletter_id", "birth_year"}
        )
)
public class NewsletterDailyReceipt extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate arrivedDate;

    @Column(nullable = false)
    private Long newsletterId;

    // 받은 회원의 출생 연도. 생년월일을 등록하지 않았으면 0
    @Column(nullable = false)
    private int birthYear;

    @Column(nullable = false)
    private int receivedCount;

    @Builder
    public NewsletterDailyReceipt(
            Long id,
            @NonNull LocalDate arrivedDate,
            @NonNull Long newsletterId,
            int birthYear,
            int receivedCount
    ) {
        this.id = id;
        this.arrivedDate = arrivedDate;
        this.newsletterId = newsletterId;
        this.birthYear = birthYear;
        this.receivedCount = receivedCount;
    }
}
