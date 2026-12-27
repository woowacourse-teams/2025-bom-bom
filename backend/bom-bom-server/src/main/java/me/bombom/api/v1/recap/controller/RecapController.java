package me.bombom.api.v1.recap.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Clock;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.common.resolver.LoginMember;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.recap.domain.RecapPeriod;
import me.bombom.api.v1.recap.dto.response.RecapResponse;
import me.bombom.api.v1.recap.service.RecapService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Recap")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/members/me/recaps")
public class RecapController {

    private final RecapService service;
    private final Clock clock;

    @Operation(summary = "기간별 리캡 노출 여부 조회", parameters = {
            @Parameter(name = "startDate", required = true, example = "2026-01-01"),
            @Parameter(name = "endDate", required = true, example = "2026-12-26")
    })
    @GetMapping("/visibility")
    public ResponseEntity<Boolean> checkVisibility(
            @LoginMember Member member,
            @Parameter(hidden = true) @RequestParam MultiValueMap<String, String> params
    ) {
        return privateResponse(service.checkVisibility(member, RecapPeriod.from(params, LocalDateTime.now(clock))));
    }

    @Operation(summary = "기간별 리캡 조회", parameters = {
            @Parameter(name = "startDate", required = true, example = "2026-01-01"),
            @Parameter(name = "endDate", required = true, example = "2026-12-26")
    })
    @GetMapping
    public ResponseEntity<RecapResponse> summarizeRecap(
            @LoginMember Member member,
            @Parameter(hidden = true) @RequestParam MultiValueMap<String, String> params
    ) {
        return privateResponse(service.summarizeRecap(member, RecapPeriod.from(params, LocalDateTime.now(clock))));
    }

    private <T> ResponseEntity<T> privateResponse(T body) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore().cachePrivate()).body(body);
    }
}
