package me.bombom.api.v1.bomi.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import me.bombom.api.v1.bomi.domain.BomiItemUnlockCondition;
import me.bombom.api.v1.bomi.domain.BomiUnlockType;

public record BomiUnlockConditionResponse(

        @Schema(description = "해금 조건 종류. SECRET은 조건을 공개하지 않으며 자동으로 열리지 않는다", requiredMode = RequiredMode.REQUIRED)
        BomiUnlockType type,

        @Schema(description = "기준값. 참여·수료는 횟수, 연속 읽기는 일수, 비공개(SECRET)는 쓰지 않아 0", requiredMode = RequiredMode.REQUIRED)
        int threshold
) {

    public static BomiUnlockConditionResponse from(BomiItemUnlockCondition condition) {
        return new BomiUnlockConditionResponse(condition.getType(), condition.getThreshold());
    }
}
