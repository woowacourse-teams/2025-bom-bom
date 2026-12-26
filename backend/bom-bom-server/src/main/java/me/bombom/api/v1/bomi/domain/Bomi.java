package me.bombom.api.v1.bomi.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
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
 * 회원이 저장한 봄이. 저장한 적 없는 회원은 행이 없고 카탈로그의 기본 모습을 쓴다.
 * 저장은 동시 첫 저장에 대비해 BomiRepository의 upsert로만 한다.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Bomi extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long memberId;

    @Embedded
    private BomiLook look;

    @Builder
    public Bomi(Long id, @NonNull Long memberId, @NonNull BomiLook look) {
        this.id = id;
        this.memberId = memberId;
        this.look = look;
    }
}
