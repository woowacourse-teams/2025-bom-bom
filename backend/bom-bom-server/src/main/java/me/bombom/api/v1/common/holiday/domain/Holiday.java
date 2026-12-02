package me.bombom.api.v1.common.holiday.domain;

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

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "holiday", uniqueConstraints = {
        @UniqueConstraint(name = "uk_holiday_date", columnNames = { "date" })
})
public class Holiday extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private boolean apiManaged;

    @Builder
    public Holiday(Long id, @NonNull LocalDate date, @NonNull String name, boolean apiManaged) {
        this.apiManaged = apiManaged;
        this.id = id;
        this.date = date;
        this.name = name;
    }

    public void updateName(@NonNull String name) {
        this.name = name;
    }
}
