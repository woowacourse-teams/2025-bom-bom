package me.bombom.api.v1.bomi.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import me.bombom.api.v1.common.BaseEntity;

/**
 * 회원이 받은 아이템. 기본 아이템은 모든 회원이 가진 것으로 보고 여기에 넣지 않는다.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BomiItemOwnership extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false)
    private Long itemId;

    /**
     * 회원이 새로 받은 아이템을 꾸미기 화면에서 인지한 시각. NULL이면 새 아이템(NEW)이다.
     */
    private LocalDateTime acknowledgedAt;

    @Builder
    public BomiItemOwnership(Long id, @NonNull Long memberId, @NonNull Long itemId) {
        this.id = id;
        this.memberId = memberId;
        this.itemId = itemId;
    }
}
