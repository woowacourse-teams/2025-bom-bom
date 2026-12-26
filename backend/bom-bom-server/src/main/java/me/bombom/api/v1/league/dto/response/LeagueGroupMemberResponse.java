package me.bombom.api.v1.league.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import me.bombom.api.v1.badge.dto.response.BadgesResponse;
import me.bombom.api.v1.bomi.domain.BomiLook;
import me.bombom.api.v1.bomi.dto.response.BomiLookResponse;
import me.bombom.api.v1.league.domain.LeagueMember;
import me.bombom.api.v1.league.dto.LeagueMemberProfile;

public record LeagueGroupMemberResponse(

        @Schema(description = "조 안의 순위. 공동 순위 없이 1부터 차례로 매긴다", requiredMode = Schema.RequiredMode.REQUIRED)
        int rank,

        @NotNull
        String nickname,

        @Schema(description = "이번 주 XP", requiredMode = Schema.RequiredMode.REQUIRED)
        int score,

        @Schema(description = "옛 봄이 키우기 단계. 없으면 null. bomi로 대체되어 클라이언트 배포 후 제거한다", deprecated = true)
        Integer petLevel,

        BadgesResponse badges,
        @Schema(description = "봄이 모습. 저장한 적 없는 회원은 기본 모습이다. 봄이 카탈로그 데이터 오류로 기본 모습을 만들 수 없으면 null이다", nullable = true, requiredMode = Schema.RequiredMode.REQUIRED)
        BomiLookResponse bomi
) {

    public static LeagueGroupMemberResponse of(
            int rank,
            LeagueMember leagueMember,
            LeagueMemberProfile profile,
            BadgesResponse badges,
            BomiLook bomiLook
    ) {
        return new LeagueGroupMemberResponse(
                rank,
                profile.nickname(),
                leagueMember.getScore(),
                profile.petLevel(),
                badges,
                BomiLookResponse.fromNullable(bomiLook)
        );
    }
}
