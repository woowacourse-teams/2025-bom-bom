package me.bombom.api.v1.newsletter.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import java.util.List;
import me.bombom.api.v1.common.validation.ValidCountryCode;
import me.bombom.api.v1.newsletter.domain.NewsletterRankingAgeGroup;
import me.bombom.api.v1.newsletter.domain.NewsletterRankingSort;
import me.bombom.api.v1.newsletter.dto.CategoryNameResponse;
import me.bombom.api.v1.newsletter.dto.NewsletterRankingResponse;
import me.bombom.api.v1.newsletter.dto.NewsletterWithDetailResponse;
import me.bombom.api.v1.newsletter.dto.NewslettersResponse;
import org.springframework.web.bind.annotation.RequestParam;

@Tag(name = "Newsletter", description = "뉴스레터 관련 API")
public interface NewsletterControllerApi {

    String DEFAULT_RANKING_LIMIT = "20";
    int MAX_RANKING_LIMIT = 100;
    String RANKING_LIMIT_MESSAGE = "limit는 " + MAX_RANKING_LIMIT + " 이하의 값이어야 합니다.";

    @Operation(summary = "뉴스레터 카테고리 원문과 표시 이름 조회")
    List<CategoryNameResponse> getCategoryNames(
            @Parameter(description = "카테고리 표시 언어", schema = @Schema(allowableValues = {"ko", "en"}, defaultValue = "ko"))
            @RequestParam(defaultValue = "ko") String language
    );

    @Operation(
            summary = "뉴스레터 목록 조회",
            description = """
                    카테고리 목록과 뉴스레터 목록을 함께 반환합니다.
                    - categories: 조회 조건에 부합하는 뉴스레터가 존재하는 카테고리 목록
                    - newsletters: 필터링된 뉴스레터 목록
                    - language는 이름과 설명의 표시 언어이며 발행 국가를 제한하지 않습니다.
                    - publicationCountry를 생략하면 발행 국가가 등록되지 않은 뉴스레터도 포함합니다.
                    - categoryId는 뉴스레터 목록에만 적용합니다.
                    - includeSuspended=false: 발행중(ACTIVE) 뉴스레터만 반환합니다.
                    - includeSuspended=true: 발행중(ACTIVE) 및 6개월 이내 휴재(SUSPENDED) 뉴스레터를 포함합니다.
                    - 6개월 초과 휴재(SUSPENDED)와 폐간(DISCONTINUED)은 항상 제외됩니다.
            """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "뉴스레터 목록 조회 성공"),
            @ApiResponse(responseCode = "400", description = "지원하지 않는 언어 또는 국가 코드")
    })
    NewslettersResponse getNewsletters(
            @Parameter(hidden = true) Long memberId,
            @Parameter(description = "휴재 뉴스레터 포함 여부") @RequestParam(required = false, defaultValue = "false") boolean includeSuspended,
            @Parameter(description = "카테고리 ID (미입력 시 전체)") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "응답 언어", schema = @Schema(allowableValues = {"ko", "en"}, defaultValue = "ko"))
            @RequestParam(required = false, defaultValue = "ko") String language,
            @Parameter(description = "발행 국가 코드 (ISO 3166-1 alpha-2 대문자, 생략 시 전체)", example = "GB")
            @RequestParam(required = false) @ValidCountryCode String publicationCountry
    );

    @Operation(
            summary = "뉴스레터 순위 조회",
            description = """
                    매일 새벽에 한 번 매기는 순위입니다. 발행중(ACTIVE) 뉴스레터만 나옵니다.
                    - sort=SUBSCRIBER_COUNT: 구독자가 많은 순서
                    - sort=READ_RATE: 구독자가 받은 글 중 읽은 글의 비율이 높은 순서. 어제까지 30일 동안 도착한 글로 계산하고, 받은 글이 300개 이상인 뉴스레터만 나옵니다.
                    - ageGroup=ALL: 모든 회원을 합친 순위. 로그인하지 않아도 볼 수 있습니다.
                    - ageGroup=AGE10S~AGE50PLUS: 그 연령대 회원만 따로 센 순위. 생년월일을 등록한 회원만 볼 수 있습니다.
            """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "뉴스레터 순위 조회 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 값 또는 지원하지 않는 언어 코드", content = @Content),
            @ApiResponse(responseCode = "401", description = "연령별 순위를 로그인하지 않고 조회함", content = @Content),
            @ApiResponse(responseCode = "403", description = "연령별 순위를 생년월일을 등록하지 않은 회원이 조회함", content = @Content)
    })
    NewsletterRankingResponse getNewsletterRanking(
            @Parameter(hidden = true) Long memberId,
            @Parameter(description = "순위 기준") @RequestParam NewsletterRankingSort sort,
            @Parameter(description = "연령대 (미입력 시 전체)")
            @RequestParam(required = false, defaultValue = "ALL") NewsletterRankingAgeGroup ageGroup,
            @Parameter(description = "응답 언어", schema = @Schema(allowableValues = {"ko", "en"}, defaultValue = "ko"))
            @RequestParam(required = false, defaultValue = "ko") String language,
            @Parameter(description = "최대 조회 개수 (1~100)")
            @RequestParam(required = false, defaultValue = DEFAULT_RANKING_LIMIT)
            @Positive(message = "limit는 1 이상의 값이어야 합니다.")
            @Max(value = MAX_RANKING_LIMIT, message = RANKING_LIMIT_MESSAGE)
            int limit
    );

    @Operation(
            summary = "뉴스레터 상세 조회",
            description = "특정 뉴스레터 상세 조회를 합니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "뉴스레터 상세 조회 성공"),
            @ApiResponse(responseCode = "400", description = "유효하지 않은 ID 또는 지원하지 않는 언어 코드", content = @Content),
            @ApiResponse(responseCode = "404", description = "뉴스레터를 찾을 수 없음", content = @Content)
    })
    NewsletterWithDetailResponse getNewsletterWithDetail(
            @Parameter(hidden = true) Long memberId,
            @Positive(message = "id는 1 이상의 값이어야 합니다.")
            @Parameter(description = "뉴스레터 ID") Long id,
            @Parameter(description = "응답 언어", schema = @Schema(allowableValues = {"ko", "en"}, defaultValue = "ko"))
            @RequestParam(required = false, defaultValue = "ko") String language
    );
}
