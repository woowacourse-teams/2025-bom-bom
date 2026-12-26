package me.bombom.api.v1.league.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import me.bombom.api.v1.league.domain.LeagueGroup;
import me.bombom.api.v1.league.domain.LeagueMember;
import me.bombom.api.v1.league.domain.LeagueResult;
import me.bombom.api.v1.league.domain.LeagueTier;

public record LeagueLastResultResponse(

        @NotNull
        LeagueResult result,

        @Schema(description = "지난주에 겨룬 단계")
        @NotNull
        LeagueTier tier,

        @Schema(description = "결과에 따라 옮겨 간 단계. 그대로면 tier와 같다")
        @NotNull
        LeagueTier nextTier,

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        int groupNo,

        @Schema(description = "지난주 이 단계의 조 수. 하나뿐이면 화면에 조 번호를 붙이지 않는다", requiredMode = Schema.RequiredMode.REQUIRED)
        int groupCount,

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        int rank,

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        int score
) {

    public static LeagueLastResultResponse of(LeagueGroup group, int groupCount, LeagueMember leagueMember) {
        return new LeagueLastResultResponse(
                leagueMember.getResult(),
                group.getTier(),
                leagueMember.getResult().nextTier(group.getTier()),
                group.getGroupNo(),
                groupCount,
                leagueMember.getFinalRank(),
                leagueMember.getScore()
        );
    }
}
