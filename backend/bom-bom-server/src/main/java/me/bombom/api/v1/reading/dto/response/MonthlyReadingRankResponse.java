package me.bombom.api.v1.reading.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;
import me.bombom.api.v1.badge.dto.response.BadgesResponse;
import me.bombom.api.v1.bomi.domain.BomiLook;
import me.bombom.api.v1.bomi.dto.response.BomiLookResponse;
import me.bombom.api.v1.league.domain.LeagueTier;
import me.bombom.api.v1.common.PreviousRanks;
import me.bombom.api.v1.common.RankChange;
import me.bombom.api.v1.reading.dto.MonthlyReadingRankFlat;

public record MonthlyReadingRankResponse(

        @NotNull
        String nickname,

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        long rank,

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        int monthlyReadCount,

        @Schema(description = "어제보다 오른 계단 수. 내려갔으면 음수, 견줄 어제 순위가 없으면 null")
        Long rankChange,

        @Schema(description = "어제까지 순위에 없다가 새로 들어왔는지", requiredMode = Schema.RequiredMode.REQUIRED)
        boolean isNew,

        @Schema(description = "이번 주 리그 단계. 리그에 참여하지 않으면 null")
        LeagueTier leagueTier,

        BadgesResponse badges,
        @Schema(description = "봄이 모습. 저장한 적 없는 회원은 기본 모습이다. 봄이 카탈로그 데이터 오류로 기본 모습을 만들 수 없으면 null이다", nullable = true, requiredMode = Schema.RequiredMode.REQUIRED)
        BomiLookResponse bomi
) {

    public static MonthlyReadingRankResponse of(
            MonthlyReadingRankFlat flat,
            PreviousRanks previousRanks,
            BomiLook bomiLook
    ) {
        RankChange rankChange = previousRanks.compare(flat.rank(), flat.previousRank());
        return new MonthlyReadingRankResponse(
                flat.nickname(),
                flat.rank(),
                flat.monthlyReadCount(),
                rankChange.steps(),
                rankChange.isNew(),
                LeagueTier.ofNullable(flat.leagueTier()),
                BadgesResponse.from(flat),
                BomiLookResponse.fromNullable(bomiLook)
        );
    }

    public static List<MonthlyReadingRankResponse> of(
            List<MonthlyReadingRankFlat> flats,
            PreviousRanks previousRanks,
            Map<Long, BomiLook> bomiLooks
    ) {
        return flats.stream()
                .map(flat -> of(flat, previousRanks, bomiLooks.get(flat.memberId())))
                .toList();
    }
}
