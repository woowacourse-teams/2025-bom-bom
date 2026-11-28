package me.bombom.api.v1.literacyquiz.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.common.resolver.LoginMember;
import me.bombom.api.v1.common.util.ClientIpResolver;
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
import me.bombom.api.v1.literacyquiz.service.LiteracyQuizService;
import me.bombom.api.v1.literacyquiz.service.LiteracyQuizStartRateLimiter;
import me.bombom.api.v1.member.domain.Member;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/literacy-quiz")
public class LiteracyQuizController implements LiteracyQuizControllerApi {

    private final LiteracyQuizService literacyQuizService;
    private final LiteracyQuizStartRateLimiter literacyQuizStartRateLimiter;

    @Override
    @GetMapping("/summary")
    public LiteracyQuizSummaryResponse getSummary() {
        return literacyQuizService.getSummary();
    }

    @Override
    @PostMapping("/attempts")
    @ResponseStatus(HttpStatus.CREATED)
    public StartLiteracyQuizAttemptResponse start(
            @LoginMember(anonymous = true, allowInvalidToken = true) Member member,
            @Valid @RequestBody StartLiteracyQuizAttemptRequest request,
            HttpServletRequest httpServletRequest
    ) {
        // DB 커넥션을 빌리기 전에 IP당 시작 횟수부터 막는다.
        literacyQuizStartRateLimiter.acquire(ClientIpResolver.resolve(httpServletRequest));
        return literacyQuizService.start(member, request);
    }

    @Override
    @PostMapping("/attempts/{attemptCode}/submission")
    public LiteracyQuizSubmissionResponse submit(
            @PathVariable String attemptCode,
            @Valid @RequestBody SubmitLiteracyQuizAttemptRequest request
    ) {
        return literacyQuizService.submit(attemptCode, request);
    }

    @Override
    @PutMapping("/attempts/{attemptCode}/nickname")
    public LiteracyQuizNicknameResponse registerNickname(
            @PathVariable String attemptCode,
            @Valid @RequestBody RegisterLiteracyQuizNicknameRequest request
    ) {
        return literacyQuizService.registerNickname(attemptCode, request);
    }

    @Override
    @GetMapping("/ranking")
    public LiteracyQuizRankingResponse getRanking(@RequestParam(required = false) String attemptCode) {
        return literacyQuizService.getRanking(attemptCode);
    }

    @Override
    @GetMapping("/challenges/{attemptCode}")
    public LiteracyQuizRecordResponse getChallenge(@PathVariable String attemptCode) {
        return literacyQuizService.getChallenge(attemptCode);
    }

    @Override
    @PostMapping("/attempts/claim")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void claim(
            @LoginMember Member member,
            @Valid @RequestBody ClaimLiteracyQuizAttemptsRequest request
    ) {
        literacyQuizService.claim(member, request);
    }
}
