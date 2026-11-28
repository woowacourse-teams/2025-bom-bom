package me.bombom.api.v1.literacyquiz.service;

import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.literacyquiz.config.LiteracyQuizProperties;
import me.bombom.api.v1.literacyquiz.domain.LiteracyQuizAttempt;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

/**
 * 도전장 링크를 메신저·SNS가 미리볼 때 쓰는 OG 메타 HTML을 만든다. 사람은 바로 퀴즈 화면으로 넘어간다.
 */
@Component
@RequiredArgsConstructor
public class LiteracyQuizChallengePageRenderer {

    private static final String QUIZ_PATH = "/literacy";
    private static final String CHALLENGE_PATH = "/literacy/c/";
    private static final String CHALLENGE_QUERY =
            "&utm_source=literacy_challenge&utm_medium=share&utm_campaign=literacy_quiz_1";
    private static final String CHALLENGE_IMAGE_PATH = "/assets/png/literacy/og-challenge-%d.png";
    private static final String DEFAULT_IMAGE_PATH = "/assets/png/og-image.png";
    private static final String QUIZ_TITLE = "제1회 봄봄 문해력 평가";
    private static final String QUIZ_DESCRIPTION = "5문항·5분, 설명서·규정·법조문을 제대로 읽고 있을까요? 제1회 봄봄 문해력 평가";
    private static final String QUIZ_SUFFIX = "! 제1회 봄봄 문해력 평가 (5문항·5분)";

    private final LiteracyQuizProperties properties;

    public String renderChallenge(LiteracyQuizAttempt attempt) {
        String webBaseUrl = properties.webBaseUrl();
        String sender = attempt.hasNickname() ? attempt.getNickname() + "님이" : "친구가";
        int correctCount = attempt.getCorrectCount();
        String description = "5문제 중 %d개 · %s. %s%s".formatted(
                correctCount,
                formatElapsed(attempt.getElapsedSeconds()),
                winCondition(correctCount),
                QUIZ_SUFFIX
        );
        return render(
                sender + " 문해력 평가 도전장을 보냈어요",
                description,
                webBaseUrl + CHALLENGE_IMAGE_PATH.formatted(correctCount),
                webBaseUrl + CHALLENGE_PATH + attempt.getAttemptCode(),
                webBaseUrl + QUIZ_PATH + "?c=" + attempt.getAttemptCode() + CHALLENGE_QUERY
        );
    }

    public String renderDefault() {
        String webBaseUrl = properties.webBaseUrl();
        return render(
                QUIZ_TITLE,
                QUIZ_DESCRIPTION,
                webBaseUrl + DEFAULT_IMAGE_PATH,
                webBaseUrl + QUIZ_PATH,
                webBaseUrl + QUIZ_PATH
        );
    }

    private String render(
            String title,
            String description,
            String imageUrl,
            String pageUrl,
            String redirectUrl
    ) {
        String escapedTitle = escape(title);
        String escapedDescription = escape(description);
        String escapedImageUrl = escape(imageUrl);
        String escapedPageUrl = escape(pageUrl);
        String escapedRedirectUrl = escape(redirectUrl);
        return """
                <!doctype html>
                <html lang="ko">
                <head>
                <meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <title>%1$s</title>
                <meta name="description" content="%2$s">
                <meta property="og:type" content="website">
                <meta property="og:site_name" content="봄봄">
                <meta property="og:title" content="%1$s">
                <meta property="og:description" content="%2$s">
                <meta property="og:image" content="%3$s">
                <meta property="og:image:width" content="1200">
                <meta property="og:image:height" content="630">
                <meta property="og:url" content="%4$s">
                <meta name="twitter:card" content="summary_large_image">
                <meta name="twitter:title" content="%1$s">
                <meta name="twitter:description" content="%2$s">
                <meta name="twitter:image" content="%3$s">
                <meta http-equiv="refresh" content="0;url=%5$s">
                </head>
                <body>
                <p><a id="literacy-quiz-link" href="%5$s">문해력 평가 풀러 가기</a></p>
                <script>location.replace(document.getElementById("literacy-quiz-link").href);</script>
                </body>
                </html>
                """.formatted(escapedTitle, escapedDescription, escapedImageUrl, escapedPageUrl, escapedRedirectUrl);
    }

    /**
     * UTF-8로 응답하므로 한글은 그대로 두고 &lt; &gt; &quot; &amp; &#39; 만 바꾼다.
     */
    private String escape(String value) {
        return HtmlUtils.htmlEscape(value, StandardCharsets.UTF_8.name());
    }

    private String formatElapsed(int elapsedSeconds) {
        return "%d분 %d초".formatted(elapsedSeconds / 60, elapsedSeconds % 60);
    }

    private String winCondition(int correctCount) {
        return switch (correctCount) {
            case 0 -> "1개만 맞혀도 이겨요";
            case 1 -> "2개 이상 맞히면 이겨요";
            case 2 -> "3개 이상 맞히면 이겨요";
            case 3 -> "4개 이상 맞히면 이겨요";
            case 4 -> "한 문제 차이! 만점이면 이겨요";
            default -> "만점 기록! 같은 점수면 더 빨리 풀어야 이겨요";
        };
    }
}
