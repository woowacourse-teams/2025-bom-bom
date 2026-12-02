package me.bombom.api.v1.subscribe.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import java.util.List;
import me.bombom.api.v1.common.resolver.LoginMember;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.subscribe.dto.response.SubscribedNewsletterResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Tag(name = "Subscription", description = "구독 관련 API")
public interface SubscribeControllerApi {

    @Operation(summary = "구독한 뉴스레터 목록 조회", description = "현재 로그인한 사용자가 구독한 뉴스레터 목록을 조회합니다.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "구독한 뉴스레터 목록 조회 성공"),
        @ApiResponse(responseCode = "400", description = "지원하지 않는 언어 코드"),
        @ApiResponse(responseCode = "401", description = "인증 실패")
    })
    List<SubscribedNewsletterResponse> getSubscribedNewsletters(
            @Parameter(hidden = true) @LoginMember Member member,
            @Parameter(description = "응답 언어", schema = @Schema(allowableValues = {"ko", "en"}, defaultValue = "ko"))
            @RequestParam(required = false, defaultValue = "ko") String language
    );

    @Operation(summary = "뉴스레터 구독 취소", description = "뉴스레터 구독 취소를 요청합니다. 자동 취소가 비동기로 진행되며, 실패 시 구독 목록에서 수동 취소 링크를 확인할 수 있습니다.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "구독 취소 성공"),
        @ApiResponse(responseCode = "401", description = "인증 실패")
    })
    void unsubscribe(
            @Parameter(hidden = true) @LoginMember Member member,
            @PathVariable @Positive(message = "id는 1 이상의 값이어야 합니다.") Long subscriptionId
    );
}
