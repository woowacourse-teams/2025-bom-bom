package me.bombom.api.v1.league.controller;

import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.common.resolver.LoginMember;
import me.bombom.api.v1.league.domain.LeagueTier;
import me.bombom.api.v1.league.dto.response.LeagueGroupResponse;
import me.bombom.api.v1.league.dto.response.LeagueOverviewResponse;
import me.bombom.api.v1.league.dto.response.MyLeagueResponse;
import me.bombom.api.v1.league.service.LeagueService;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/leagues")
public class LeagueController implements LeagueControllerApi {

    private final LeagueService leagueService;

    @Override
    @GetMapping
    public LeagueOverviewResponse getOverview() {
        return leagueService.getOverview();
    }

    @Override
    @GetMapping("/{tier}/groups/{groupNo}")
    public LeagueGroupResponse getGroup(
            @PathVariable LeagueTier tier,
            @PathVariable @Positive(message = "groupNo는 1 이상의 값이어야 합니다.") int groupNo
    ) {
        return leagueService.getGroup(tier, groupNo);
    }

    @Override
    @GetMapping("/me")
    public MyLeagueResponse getMyLeague(@LoginMember Long memberId) {
        return leagueService.getMyLeague(memberId);
    }

    @Override
    @PostMapping("/me/last-result/check")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void checkLastResult(@LoginMember Long memberId) {
        leagueService.checkLastResult(memberId);
    }
}
