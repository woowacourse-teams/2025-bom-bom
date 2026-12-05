package me.bombom.api.v1.literacyquiz.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import me.bombom.api.v1.literacyquiz.dto.request.ClaimLiteracyQuizAttemptsRequest;
import me.bombom.api.v1.literacyquiz.dto.request.RegisterLiteracyQuizNicknameRequest;
import me.bombom.api.v1.literacyquiz.dto.request.StartLiteracyQuizAttemptRequest;
import me.bombom.api.v1.literacyquiz.dto.request.SubmitLiteracyQuizAttemptRequest;
import me.bombom.api.v1.literacyquiz.dto.response.LiteracyQuizNicknameResponse;
import me.bombom.api.v1.literacyquiz.dto.response.LiteracyQuizRankingResponse;
import me.bombom.api.v1.literacyquiz.dto.response.LiteracyQuizRecordResponse;
import me.bombom.api.v1.literacyquiz.dto.response.LiteracyQuizSubmissionResponse;
import me.bombom.api.v1.literacyquiz.dto.response.LiteracyQuizSummaryResponse;
import me.bombom.api.v1.literacyquiz.dto.response.StartLiteracyQuizAttemptResponse;
import me.bombom.api.v1.member.domain.Member;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@Tag(name = "LiteracyQuiz", description = "제1회 봄봄 문해력 평가 API. claim 외에는 로그인 없이 쓴다.")
public interface LiteracyQuizControllerApi {

    @Operation(
            summary = "시작 화면 요약 조회",
            description = "참여자 수(participantCount: 첫 도전을 제출한 사람), 시작한 사람 수(challengerCount: 제출 여부와 "
                    + "관계없이 한 번이라도 시작한 사람), 닉네임을 등록한 1등을 반환합니다. 시작 화면의 응시 인원은 "
                    + "challengerCount를 씁니다. 1등이 없으면 topRanker는 null입니다. 값은 최대 15초 늦을 수 있습니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공")
    })
    LiteracyQuizSummaryResponse getSummary();

    @Operation(
            summary = "도전 시작",
            description = "시도 코드를 발급합니다. 그 방문자(로그인했으면 회원 포함)의 첫 시도만 ranked가 true입니다. "
                    + "없는 invitedByCode는 무시합니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "시작 성공"),
            @ApiResponse(responseCode = "400", description = "요청 형식 오류", content = @Content),
            @ApiResponse(responseCode = "429", description = "IP당 시작 횟수 제한 초과", content = @Content)
    })
    StartLiteracyQuizAttemptResponse start(
            @Parameter(hidden = true) Member member,
            @Valid @RequestBody StartLiteracyQuizAttemptRequest request,
            @Parameter(hidden = true) HttpServletRequest httpServletRequest
    );

    @Operation(
            summary = "답안 제출",
            description = "채점 결과와 정답·해설을 반환합니다. 걸린 시간은 서버가 시작 시각부터 계산합니다(최대 3600초). "
                    + "너무 빨리(기본 30초 미만) 제출하면 순위에서 빠집니다(ranked=false). visitorId가 시작할 때와 다르면 404입니다. "
                    + "이미 제출한 시도에 같은 visitorId로 다시 보내면 새 답안은 무시하고 저장된 결과를 200으로 돌려줍니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "제출 성공 또는 이미 제출한 결과"),
            @ApiResponse(responseCode = "400", description = "답안 형식 오류", content = @Content),
            @ApiResponse(responseCode = "404", description = "없는 시도 코드 또는 다른 방문자의 시도", content = @Content)
    })
    LiteracyQuizSubmissionResponse submit(
            @PathVariable String attemptCode,
            @Valid @RequestBody SubmitLiteracyQuizAttemptRequest request
    );

    @Operation(
            summary = "랭킹 닉네임 등록·변경",
            description = "제출을 마친 순위 대상 시도만 등록할 수 있습니다. 다시 부르면 이름을 바꿉니다. "
                    + "visitorId가 시작할 때와 다르면 404입니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "등록 성공"),
            @ApiResponse(responseCode = "400", description = "길이·금칙어·보이지 않는 문자 위반", content = @Content),
            @ApiResponse(responseCode = "404", description = "없는 시도 코드 또는 다른 방문자의 시도", content = @Content),
            @ApiResponse(responseCode = "409", description = "미제출 또는 순위 제외 시도", content = @Content)
    })
    LiteracyQuizNicknameResponse registerNickname(
            @PathVariable String attemptCode,
            @Valid @RequestBody RegisterLiteracyQuizNicknameRequest request
    );

    @Operation(
            summary = "랭킹 조회",
            description = "20위까지와, attemptCode를 주면 내 순위를 반환합니다. 내가 20위 밖이면 around에 앞뒤 2명을 담습니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공")
    })
    LiteracyQuizRankingResponse getRanking(@RequestParam(required = false) String attemptCode);

    @Operation(summary = "도전장 조회", description = "제출을 마친 시도의 닉네임과 기록을 반환합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공"),
            @ApiResponse(responseCode = "404", description = "없거나 제출하지 않은 시도", content = @Content)
    })
    LiteracyQuizRecordResponse getChallenge(@PathVariable String attemptCode);

    @Operation(summary = "로그인 전 시도에 회원 연결", description = "그 visitorId의 회원 없는 시도에 로그인한 회원을 채웁니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "연결 성공"),
            @ApiResponse(responseCode = "400", description = "요청 형식 오류", content = @Content),
            @ApiResponse(responseCode = "401", description = "로그인하지 않음", content = @Content)
    })
    void claim(
            @Parameter(hidden = true) Member member,
            @Valid @RequestBody ClaimLiteracyQuizAttemptsRequest request
    );
}
