package me.bombom.api.v1.league.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;
import me.bombom.api.v1.league.domain.LeagueTier;
import me.bombom.api.v1.league.dto.LeagueGroupSize;

public record LeagueTierResponse(

        @NotNull
        LeagueTier tier,

        @Schema(description = "이번 주 이 단계의 조 수. 회원이 없으면 0", requiredMode = Schema.RequiredMode.REQUIRED)
        int groupCount
) {

    /**
     * 회원이 없는 단계도 화면에서 고를 수 있으므로 여덟 단계를 모두 담는다.
     */
    public static List<LeagueTierResponse> from(List<LeagueGroupSize> groupSizes) {
        return Arrays.stream(LeagueTier.values())
                .map(tier -> new LeagueTierResponse(tier, countGroups(groupSizes, tier)))
                .toList();
    }

    private static int countGroups(List<LeagueGroupSize> groupSizes, LeagueTier tier) {
        return (int) groupSizes.stream()
                .filter(groupSize -> groupSize.tier() == tier)
                .count();
    }
}
