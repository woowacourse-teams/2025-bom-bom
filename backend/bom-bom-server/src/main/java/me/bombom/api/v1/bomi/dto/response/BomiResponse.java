package me.bombom.api.v1.bomi.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import java.util.List;
import me.bombom.api.v1.bomi.domain.BomiLook;
import me.bombom.api.v1.bomi.domain.BomiPose;

public record BomiResponse(

        @Schema(description = "포즈", requiredMode = RequiredMode.REQUIRED)
        BomiPose pose,

        @Schema(description = "슬롯별 착용 아이템 id", requiredMode = RequiredMode.REQUIRED)
        BomiItemsResponse items,

        @Schema(description = "부여받은 아이템 id 목록(오름차순). 기본 아이템은 카탈로그의 isBasic으로 판단한다", requiredMode = RequiredMode.REQUIRED)
        List<Long> ownedItemIds
) {

    public static BomiResponse of(BomiLook look, List<Long> ownedItemIds) {
        return new BomiResponse(look.getPose(), BomiItemsResponse.from(look), ownedItemIds);
    }
}
