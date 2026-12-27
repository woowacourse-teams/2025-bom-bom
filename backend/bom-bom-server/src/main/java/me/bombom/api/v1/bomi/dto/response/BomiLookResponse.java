package me.bombom.api.v1.bomi.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import me.bombom.api.v1.bomi.domain.BomiLook;
import me.bombom.api.v1.bomi.domain.BomiPose;

/**
 * 다른 회원의 봄이 모습. 랭킹·리그처럼 여러 회원을 그릴 때 쓰며, 그림은 카탈로그(GET /api/v1/bomi/items)로 그린다.
 */
public record BomiLookResponse(

        @Schema(description = "포즈", requiredMode = RequiredMode.REQUIRED)
        BomiPose pose,

        @Schema(description = "슬롯별 착용 아이템 id", requiredMode = RequiredMode.REQUIRED)
        BomiItemsResponse items
) {

    public static BomiLookResponse from(BomiLook look) {
        return new BomiLookResponse(look.getPose(), BomiItemsResponse.from(look));
    }

    public static BomiLookResponse fromNullable(BomiLook look) {
        if (look == null) {
            return null;
        }
        return from(look);
    }
}
