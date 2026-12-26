package me.bombom.api.v1.league.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import me.bombom.api.v1.league.domain.LeagueTier;
import me.bombom.api.v1.league.dto.response.LeagueGroupResponse;
import me.bombom.api.v1.league.dto.response.LeagueOverviewResponse;
import me.bombom.api.v1.league.dto.response.MyLeagueResponse;

@Tag(name = "League", description = "주간 리그 API")
public interface LeagueControllerApi {

    @Operation(
            summary = "이번 주 리그 조회",
            description = "이번 주 기간과 단계별 조 수를 조회합니다. 로그인하지 않아도 볼 수 있습니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "이번 주 리그 조회 성공")
    })
    LeagueOverviewResponse getOverview();

    @Operation(
            summary = "조별 순위 조회",
            description = "한 조의 순위를 XP가 높은 순으로 조회합니다. XP가 같으면 읽은 날이 많은 순, 그래도 같으면 먼저 도달한 순입니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조별 순위 조회 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 단계나 조 번호", content = @Content),
            @ApiResponse(responseCode = "404", description = "이번 주에 없는 조", content = @Content)
    })
    LeagueGroupResponse getGroup(
            @Parameter(description = "단계 (예: DIAMOND)") LeagueTier tier,
            @Parameter(description = "조 번호 (1부터)") @Positive(message = "groupNo는 1 이상의 값이어야 합니다.") int groupNo
    );

    @Operation(
            summary = "나의 리그 조회",
            description = "이번 주 내 기록과 아직 확인하지 않은 지난주 결과를 조회합니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "나의 리그 조회 성공"),
            @ApiResponse(responseCode = "401", description = "인증 실패 (로그인 필요)", content = @Content)
    })
    MyLeagueResponse getMyLeague(@Parameter(hidden = true) Long memberId);

    @Operation(
            summary = "지난주 결과 확인",
            description = "지난주 결과 화면을 봤다고 기록해 다시 보이지 않게 합니다. 이미 확인했거나 결과가 없어도 성공합니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "지난주 결과 확인 성공"),
            @ApiResponse(responseCode = "401", description = "인증 실패 (로그인 필요)", content = @Content)
    })
    void checkLastResult(@Parameter(hidden = true) Long memberId);
}
