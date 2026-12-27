package me.bombom.api.v1.reading.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import me.bombom.api.v1.badge.dto.response.BadgesResponse;
import me.bombom.api.v1.bomi.domain.BomiLook;
import me.bombom.api.v1.bomi.dto.response.BomiLookResponse;
import me.bombom.api.v1.league.domain.LeagueTier;
import me.bombom.api.v1.reading.domain.BestMonthlyRank;
import me.bombom.api.v1.reading.dto.YearlyReadingRankFlat;

public record YearlyReadingRankResponse(

        @NotNull
        String nickname,

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        long rank,

        @Schema(description = "그 해에 읽은 수", requiredMode = Schema.RequiredMode.REQUIRED)
        long readCount,

        @Schema(description = "그 해 이달의 독서왕에서 거둔 가장 높은 순위. 마감한 달의 기록이 없으면 null")
        BestMonthlyRankResponse bestMonthlyRank,

        @Schema(description = "이번 주 리그 단계. 리그에 참여하지 않으면 null")
        LeagueTier leagueTier,

        BadgesResponse badges,
        @Schema(description = "봄이 모습. 저장한 적 없는 회원은 기본 모습이다. 봄이 카탈로그 데이터 오류로 기본 모습을 만들 수 없으면 null이다", nullable = true, requiredMode = Schema.RequiredMode.REQUIRED)
        BomiLookResponse bomi
) {

    public static YearlyReadingRankResponse of(
            YearlyReadingRankFlat flat,
            BestMonthlyRank bestMonthlyRank,
            LeagueTier leagueTier,
            BadgesResponse badges,
            BomiLook bomiLook
    ) {
        return new YearlyReadingRankResponse(
                flat.nickname(),
                flat.rank(),
                flat.readCount(),
                BestMonthlyRankResponse.from(bestMonthlyRank),
                leagueTier,
                badges,
                BomiLookResponse.fromNullable(bomiLook)
        );
    }
}
