package me.bombom.api.v1.league.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.DayOfWeek;
import java.util.List;
import me.bombom.api.v1.league.domain.LeagueGroup;
import me.bombom.api.v1.league.domain.LeagueMember;
import me.bombom.api.v1.league.domain.LeagueTier;
import me.bombom.api.v1.league.domain.LeagueXp;

public record MyLeagueRecordResponse(

        @NotNull
        LeagueTier tier,

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        int groupNo,

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        int rank,

        @Schema(description = "이번 주 XP", requiredMode = Schema.RequiredMode.REQUIRED)
        int score,

        @Schema(description = "승급 구역에 들어가려면 더 모아야 하는 XP. 이미 들었으면 0, 다이아몬드면 null")
        Integer xpToPromotion,

        @Schema(description = "이번 주에 읽은 요일")
        @NotNull
        List<DayOfWeek> readDays,

        @Schema(description = "주 3일 이상 읽기를 이어 온 주 수", requiredMode = Schema.RequiredMode.REQUIRED)
        int keepWeeks,

        @Schema(description = "꾸준함 보너스로 받고 시작한 XP", requiredMode = Schema.RequiredMode.REQUIRED)
        int keepBonus
) {

    public static MyLeagueRecordResponse of(
            LeagueGroup group,
            LeagueMember me,
            int rank,
            Integer xpToPromotion,
            int keepWeeks
    ) {
        return new MyLeagueRecordResponse(
                group.getTier(),
                group.getGroupNo(),
                rank,
                me.getScore(),
                xpToPromotion,
                me.getReadDays(),
                keepWeeks,
                LeagueXp.ofKeepWeeks(keepWeeks)
        );
    }
}
