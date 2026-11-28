package me.bombom.api.v1.literacyquiz.controller;

import io.swagger.v3.oas.annotations.Hidden;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.literacyquiz.service.LiteracyQuizChallengePageRenderer;
import me.bombom.api.v1.literacyquiz.service.LiteracyQuizService;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * CloudFront가 /literacy/c/* 를 서버로 보내면 도전장 미리보기 HTML을 응답한다.
 */
@Hidden
@Controller
@RequiredArgsConstructor
public class LiteracyQuizChallengePageController {

    private static final MediaType TEXT_HTML_UTF8 = new MediaType(MediaType.TEXT_HTML, StandardCharsets.UTF_8);
    private static final Duration CACHE_DURATION = Duration.ofMinutes(5);

    private final LiteracyQuizService literacyQuizService;
    private final LiteracyQuizChallengePageRenderer literacyQuizChallengePageRenderer;

    @GetMapping("/literacy/c/{attemptCode}")
    public ResponseEntity<String> getChallengePage(@PathVariable String attemptCode) {
        String html = literacyQuizService.findSubmission(attemptCode)
                .map(literacyQuizChallengePageRenderer::renderChallenge)
                .orElseGet(literacyQuizChallengePageRenderer::renderDefault);
        return ResponseEntity.ok()
                .contentType(TEXT_HTML_UTF8)
                .cacheControl(CacheControl.maxAge(CACHE_DURATION).cachePublic())
                .body(html);
    }
}
