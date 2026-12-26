package me.bombom.api.v1.league.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import me.bombom.api.v1.league.domain.LeagueGroup;
import me.bombom.api.v1.league.domain.LeagueTier;
import me.bombom.api.v1.league.domain.LeagueZone;

public record LeagueGroupResponse(

        @NotNull
        LeagueTier tier,

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        int groupNo,

        @Schema(description = "위 단계로 올라가는 인원. 1위부터 이 순위까지다. 다이아몬드는 0", requiredMode = Schema.RequiredMode.REQUIRED)
        int promotionCount,

        @Schema(description = "아래 단계로 내려가는 인원. 맨 아래부터 센다. 새싹은 0", requiredMode = Schema.RequiredMode.REQUIRED)
        int demotionCount,

        @Schema(description = "순위 순으로 늘어놓은 조원")
        @NotNull
        List<LeagueGroupMemberResponse> members
) {

    public static LeagueGroupResponse of(
            LeagueGroup group,
            LeagueZone zone,
            List<LeagueGroupMemberResponse> members
    ) {
        return new LeagueGroupResponse(
                group.getTier(),
                group.getGroupNo(),
                zone.promotionCount(),
                zone.demotionCount(),
                members
        );
    }
}
