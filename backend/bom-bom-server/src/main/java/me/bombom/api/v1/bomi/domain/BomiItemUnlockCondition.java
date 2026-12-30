package me.bombom.api.v1.bomi.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import me.bombom.api.v1.common.BaseEntity;

/**
 * 아이템이 열리는 조건. 아이템 하나에 하나만 둔다. 어드민에서 설정한다.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BomiItemUnlockCondition extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long itemId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private BomiUnlockType type;

    @Column(nullable = false)
    private int threshold;

    @Builder
    public BomiItemUnlockCondition(Long id, @NonNull Long itemId, @NonNull BomiUnlockType type, int threshold) {
        this.id = id;
        this.itemId = itemId;
        this.type = type;
        this.threshold = threshold;
    }
}
