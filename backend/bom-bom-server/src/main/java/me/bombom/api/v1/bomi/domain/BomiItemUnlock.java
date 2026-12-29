package me.bombom.api.v1.bomi.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
 * 회원이 조건을 달성해 아이템이 열린 기록. 보유와 나눠 두어, 열렸지만 아직 갖지 않은 상태(포인트 구매 등)를 표현할 수 있게 한다.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BomiItemUnlock extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false)
    private Long itemId;

    @Builder
    public BomiItemUnlock(Long id, @NonNull Long memberId, @NonNull Long itemId) {
        this.id = id;
        this.memberId = memberId;
        this.itemId = itemId;
    }
}
