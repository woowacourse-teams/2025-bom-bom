package me.bombom.api.v1.recap.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Clock;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.common.Language;
import me.bombom.api.v1.common.resolver.LoginMember;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.recap.dto.request.RecapRequest;
import me.bombom.api.v1.recap.dto.response.RecapResponse;
import me.bombom.api.v1.recap.service.RecapService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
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
            @Parameter(hidden = true) @ModelAttribute RecapRequest request
    ) {
        return privateResponse(service.checkVisibility(member, request.toPeriod(LocalDateTime.now(clock))));
    }

    @Operation(summary = "기간별 리캡 조회", parameters = {
            @Parameter(name = "startDate", required = true, example = "2026-01-01"),
            @Parameter(name = "endDate", required = true, example = "2026-12-26")
    })
    @GetMapping
    public ResponseEntity<RecapResponse> summarizeRecap(
            @LoginMember Member member,
            @Parameter(hidden = true) @ModelAttribute RecapRequest request,
            @Parameter(description = "뉴스레터와 카테고리 이름 표시 언어 (ko, en)")
            @RequestParam(defaultValue = "ko") String language
    ) {
        return privateResponse(service.summarizeRecap(
                member, request.toPeriod(LocalDateTime.now(clock)), Language.fromQuery(language)
        ));
    }

    private <T> ResponseEntity<T> privateResponse(T body) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore().cachePrivate()).body(body);
    }
}
