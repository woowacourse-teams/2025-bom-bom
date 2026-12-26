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
 * 아이템의 포즈별 레이어 이미지. 클라이언트는 착용 아이템들의 이미지를 zIndex 오름차순으로 겹친다.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BomiItemImage extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long itemId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BomiPose pose;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BomiImageRole role;

    @Column(nullable = false)
    private String imageUrl;

    @Column(nullable = false)
    private int zIndex;

    @Builder
    public BomiItemImage(
            Long id,
            @NonNull Long itemId,
            @NonNull BomiPose pose,
            @NonNull BomiImageRole role,
            @NonNull String imageUrl,
            int zIndex
    ) {
        this.id = id;
        this.itemId = itemId;
        this.pose = pose;
        this.role = role;
        this.imageUrl = imageUrl;
        this.zIndex = zIndex;
    }
}
