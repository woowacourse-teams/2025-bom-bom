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

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BomiItem extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BomiSlot slot;

    /**
     * 모든 회원이 가진 아이템인지. 아니면 bomi_item_ownership에 행이 있어야 착용할 수 있다.
     */
    @Column(nullable = false)
    private boolean isBasic;

    /**
     * 꾸민 적 없는 회원에게 보여 줄 아이템인지. 필수 슬롯마다 정확히 하나다.
     */
    @Column(nullable = false)
    private boolean isDefault;

    @Column(nullable = false)
    private boolean isVisible;

    /**
     * 같은 슬롯 안에서 보이는 순서. 작을수록 앞이다.
     */
    @Column(nullable = false)
    private int displayOrder;

    @Builder
    public BomiItem(
            Long id,
            @NonNull String name,
            @NonNull BomiSlot slot,
            boolean isBasic,
            boolean isDefault,
            Boolean isVisible,
            Integer displayOrder
    ) {
        this.id = id;
        this.name = name;
        this.slot = slot;
        this.isBasic = isBasic;
        this.isDefault = isDefault;
        this.isVisible = isVisible == null || isVisible;
        this.displayOrder = displayOrder == null ? 0 : displayOrder;
    }
}
