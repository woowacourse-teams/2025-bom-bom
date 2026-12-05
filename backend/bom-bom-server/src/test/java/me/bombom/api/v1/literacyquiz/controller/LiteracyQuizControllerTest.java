package me.bombom.api.v1.literacyquiz.controller;

import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import me.bombom.support.acceptance.AcceptanceTest;
import me.bombom.support.acceptance.AcceptanceTestHeaders;
import me.bombom.support.acceptance.AdditionalAcceptanceDataSet;
import me.bombom.support.acceptance.ResetsAcceptanceData;
import me.bombom.support.time.MutableClock;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

@AcceptanceTest("acceptance/literacyquiz/literacy-quiz.json")
class LiteracyQuizControllerTest {

    private static final String BASE_PATH = "/api/v1/literacy-quiz";
    private static final String CROWDED_DATA_SET = "acceptance/literacyquiz/literacy-quiz-crowded.json";
    private static final long MEMBER_ID = 1L;
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    private static final String HIDDEN_DATA_SET = "acceptance/literacyquiz/literacy-quiz-hidden.json";
    private static final AtomicInteger IP_SEQUENCE = new AtomicInteger();
    private static final AtomicInteger CLOCK_SEQUENCE = new AtomicInteger();
    private static final Map<String, String> VISITOR_BY_ATTEMPT_CODE = Map.of(
            "STARTED1", "visitor-started",
            "CLAIMME1", "visitor-claim",
            "TOPAAAAA", "visitor-top",
            "SECONDAA", "visitor-second",
            "NONAMEAA", "visitor-noname",
            "RETRYAAA", "visitor-noname"
    );
    private static final List<List<Integer>> PERFECT_ANSWERS = List.of(
            List.of(1), List.of(1, 3), List.of(3), List.of(2), List.of(4)
    );

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MutableClock mutableClock;

    // 요약

    @Test
    void 요약은_순위_대상_제출_수와_시작한_사람_수와_닉네임을_등록한_1등을_반환한다() {
        useFreshClock();

        given(null).get(BASE_PATH + "/summary")
                .then()
                .statusCode(200)
                .body("participantCount", equalTo(5))
                .body("challengerCount", equalTo(6))
                .body("topRanker.nickname", equalTo("출근길독서왕"))
                .body("topRanker.correctCount", equalTo(5))
                .body("topRanker.elapsedSeconds", equalTo(172));
    }

    @Test
    @ResetsAcceptanceData
    void 처음_온_방문자가_시작만_해도_시작한_사람_수에_들고_다시_시작한_시도는_세지_않는다() {
        given(null).body(startBody("visitor-challenger")).post(BASE_PATH + "/attempts")
                .then()
                .statusCode(201)
                .body("ranked", equalTo(true));
        given(null).body(startBody("visitor-challenger")).post(BASE_PATH + "/attempts")
                .then()
                .statusCode(201)
                .body("ranked", equalTo(false));
        useFreshClock();

        given(null).get(BASE_PATH + "/summary")
                .then()
                .statusCode(200)
                .body("participantCount", equalTo(5))
                .body("challengerCount", equalTo(7));
    }

    // 시작

    @Test
    @ResetsAcceptanceData
    void 처음_온_방문자가_시작하면_순위_대상_시도를_만든다() {
        Map<String, Object> request = startBody("visitor-new");
        request.put("invitedByCode", "TOPAAAAA");
        request.put("entrySource", "literacy_challenge");

        String attemptCode = given(null).body(request).post(BASE_PATH + "/attempts")
                .then()
                .statusCode(201)
                .body("attemptCode", matchesPattern("^[A-HJ-NP-Z2-9]{8}$"))
                .body("startedAt", notNullValue())
                .body("ranked", equalTo(true))
                .extract()
                .path("attemptCode");

        Map<String, Object> row = queryAttempt(attemptCode);
        assertSoftly(softly -> {
            softly.assertThat(row.get("visitor_id")).isEqualTo("visitor-new");
            softly.assertThat(row.get("member_id")).isNull();
            softly.assertThat(row.get("invited_by_code")).isEqualTo("TOPAAAAA");
            softly.assertThat(row.get("entry_source")).isEqualTo("literacy_challenge");
            softly.assertThat(row.get("platform")).isEqualTo("WEB");
            softly.assertThat(row.get("submitted_at")).isNull();
        });
    }

    @Test
    @ResetsAcceptanceData
    void 같은_방문자가_다시_시작하면_순위에서_제외한다() {
        given(null).body(startBody("visitor-noname")).post(BASE_PATH + "/attempts")
                .then()
                .statusCode(201)
                .body("ranked", equalTo(false));
    }

    @Test
    @ResetsAcceptanceData
    void 로그인한_회원은_다른_기기에서도_첫_시도가_아니면_순위에서_제외하고_회원을_저장한다() {
        String attemptCode = given(MEMBER_ID).body(startBody("visitor-other-device")).post(BASE_PATH + "/attempts")
                .then()
                .statusCode(201)
                .body("ranked", equalTo(false))
                .extract()
                .path("attemptCode");

        assertSoftly(softly -> softly.assertThat(queryAttempt(attemptCode).get("member_id")).isEqualTo(MEMBER_ID));
    }

    @Test
    @ResetsAcceptanceData
    void 없는_초대_코드는_무시하고_시작한다() {
        Map<String, Object> request = startBody("visitor-invited");
        request.put("invitedByCode", "NOPE2345");

        String attemptCode = given(null).body(request).post(BASE_PATH + "/attempts")
                .then()
                .statusCode(201)
                .extract()
                .path("attemptCode");

        assertSoftly(softly -> softly.assertThat(queryAttempt(attemptCode).get("invited_by_code")).isNull());
    }

    @Test
    void 방문자_식별값이_비었거나_64자를_넘으면_400을_반환한다() {
        given(null).body(startBody(" ")).post(BASE_PATH + "/attempts").then().statusCode(400);
        given(null).body(startBody("v".repeat(65))).post(BASE_PATH + "/attempts").then().statusCode(400);
    }

    @Test
    void 플랫폼이_없거나_모르는_값이면_400을_반환한다() {
        Map<String, Object> missingPlatform = startBody("visitor-platform");
        missingPlatform.remove("platform");
        Map<String, Object> unknownPlatform = startBody("visitor-platform");
        unknownPlatform.put("platform", "PC");

        given(null).body(missingPlatform).post(BASE_PATH + "/attempts").then().statusCode(400);
        given(null).body(unknownPlatform).post(BASE_PATH + "/attempts").then().statusCode(400);
    }

    @Test
    void 유입_경로가_50자를_넘으면_400을_반환한다() {
        Map<String, Object> request = startBody("visitor-entry");
        request.put("entrySource", "a".repeat(51));

        given(null).body(request).post(BASE_PATH + "/attempts").then().statusCode(400);
    }

    @Test
    @ResetsAcceptanceData
    void 같은_IP가_한_시간에_30번을_넘게_시작하면_429를_반환하고_다음_시간에는_다시_허용한다() {
        Instant now = LocalDateTime.of(2026, 11, 28, 15, 0, 0).atZone(SEOUL).toInstant();
        mutableClock.setInstant(now);
        String clientIp = "203.0.113.77";

        for (int count = 1; count <= 30; count++) {
            givenFrom(clientIp).body(startBody("visitor-limit-" + count)).post(BASE_PATH + "/attempts")
                    .then()
                    .statusCode(201);
        }
        givenFrom(clientIp).body(startBody("visitor-limit-31")).post(BASE_PATH + "/attempts")
                .then()
                .statusCode(429)
                .body("code", equalTo("M016"));

        mutableClock.setInstant(now.plus(Duration.ofHours(1)));
        givenFrom(clientIp).body(startBody("visitor-limit-32")).post(BASE_PATH + "/attempts")
                .then()
                .statusCode(201);
    }

    @Test
    @ResetsAcceptanceData
    void CloudFront를_거친_요청은_CloudFront_IP가_아니라_사용자_IP로_시작_횟수를_센다() {
        mutableClock.setInstant(LocalDateTime.of(2026, 11, 28, 16, 0, 0).atZone(SEOUL).toInstant());
        String cloudFrontIp = "130.176.1.1";

        for (int count = 1; count <= 31; count++) {
            RestAssured.given()
                    .contentType(ContentType.JSON)
                    .accept(ContentType.JSON)
                    .header("X-Origin-Verify", "test")
                    .header("X-Forwarded-For", "198.51.100." + count + ", " + cloudFrontIp)
                    .body(startBody("visitor-cloudfront-" + count))
                    .post(BASE_PATH + "/attempts")
                    .then()
                    .statusCode(201);
        }
    }

    // 제출

    @Test
    @ResetsAcceptanceData
    void 제출하면_서버_시각으로_걸린_시간을_계산하고_채점_결과와_예상_순위를_반환한다() {
        setNow(LocalDateTime.of(2026, 11, 28, 12, 3, 51));

        submit("STARTED1", List.of(List.of(1), List.of(3, 1), List.of(3), List.of(2), List.of(1)))
                .then()
                .statusCode(200)
                .body("correctCount", equalTo(4))
                .body("elapsedSeconds", equalTo(231))
                .body("ranked", equalTo(true))
                .body("expectedRank", equalTo(5))
                .body("participantCount", equalTo(6))
                .body("questions", hasSize(5))
                .body("questions.number", contains(1, 2, 3, 4, 5))
                .body("questions.correct", contains(true, true, true, true, false))
                .body("questions[1].answer", contains(1, 3))
                .body("questions[4].answer", contains(4))
                .body("questions[0].explanation", startsWith("정답 ① · 고령자는"))
                .body("questions[0].explanation", not(containsString("<b>")));

        Map<String, Object> row = queryAttempt("STARTED1");
        assertSoftly(softly -> {
            softly.assertThat(row.get("answers")).isEqualTo("1|1,3|3|2|1");
            softly.assertThat(row.get("correct_count")).isEqualTo(4);
            softly.assertThat(row.get("submitted_at")).isNotNull();
        });
    }

    @Test
    @ResetsAcceptanceData
    void 빈_배열은_풀지_않은_문항으로_오답_처리한다() {
        setNow(LocalDateTime.of(2026, 11, 28, 12, 1, 0));

        submit("STARTED1", List.of(List.of(), List.of(1, 3), List.of(3), List.of(2), List.of(4)))
                .then()
                .statusCode(200)
                .body("correctCount", equalTo(4))
                .body("questions[0].correct", equalTo(false));

        assertSoftly(softly -> softly.assertThat(queryAttempt("STARTED1").get("answers")).isEqualTo("|1,3|3|2|4"));
    }

    @Test
    @ResetsAcceptanceData
    void 걸린_시간은_최대_3600초로_자른다() {
        setNow(LocalDateTime.of(2026, 11, 28, 14, 0, 0));

        submit("STARTED1", PERFECT_ANSWERS)
                .then()
                .statusCode(200)
                .body("correctCount", equalTo(5))
                .body("elapsedSeconds", equalTo(3600));
    }

    @Test
    @ResetsAcceptanceData
    void 순위_제외_시도를_제출하면_ranked는_false이고_예상_순위는_null이다() {
        setNow(LocalDateTime.of(2026, 11, 2, 9, 2, 0));

        submit("CLAIMME1", PERFECT_ANSWERS)
                .then()
                .statusCode(200)
                .body("ranked", equalTo(false))
                .body("expectedRank", nullValue())
                .body("participantCount", equalTo(5));
    }

    @Test
    void 이미_제출한_시도에_같은_방문자가_다른_답을_보내도_저장된_결과를_돌려준다() {
        useFreshClock();
        List<List<Integer>> wrongAnswers = List.of(List.of(2), List.of(2), List.of(1), List.of(1), List.of(1));

        submit("TOPAAAAA", wrongAnswers)
                .then()
                .statusCode(200)
                .body("correctCount", equalTo(5))
                .body("elapsedSeconds", equalTo(172))
                .body("ranked", equalTo(true))
                .body("expectedRank", equalTo(1))
                .body("participantCount", equalTo(5))
                .body("questions.correct", contains(true, true, true, true, true));

        assertSoftly(softly -> softly.assertThat(queryAttempt("TOPAAAAA").get("answers")).isEqualTo("1|1,3|3|2|4"));
    }

    @Test
    @ResetsAcceptanceData
    void 제출_응답을_못_받고_같은_방문자가_재시도하면_처음과_같은_결과를_돌려준다() {
        setNow(LocalDateTime.of(2026, 11, 28, 12, 3, 51));
        List<List<Integer>> firstAnswers = List.of(List.of(), List.of(1, 3), List.of(3), List.of(2), List.of(1));
        Map<String, Object> first = submit("STARTED1", firstAnswers)
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getMap("$");

        setNow(LocalDateTime.of(2026, 11, 28, 12, 10, 0));
        Map<String, Object> retried = submit("STARTED1", PERFECT_ANSWERS)
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getMap("$");

        Map<String, Object> row = queryAttempt("STARTED1");
        assertSoftly(softly -> {
            softly.assertThat(retried).isEqualTo(first);
            softly.assertThat(retried.get("correctCount")).isEqualTo(3);
            softly.assertThat(retried.get("elapsedSeconds")).isEqualTo(231);
            softly.assertThat(row.get("answers")).isEqualTo("|1,3|3|2|1");
            softly.assertThat(row.get("elapsed_seconds")).isEqualTo(231);
        });
    }

    @Test
    void 이미_제출한_시도라도_다른_방문자가_보내면_404를_반환한다() {
        submitAs("TOPAAAAA", "visitor-other", PERFECT_ANSWERS).then().statusCode(404);
    }

    @Test
    void 없는_시도_코드에_제출하면_404를_반환한다() {
        submit("NOTFOUND", PERFECT_ANSWERS).then().statusCode(404);
    }

    @Test
    void 답안_형식이_틀리면_400을_반환한다() {
        submit("STARTED1", PERFECT_ANSWERS.subList(0, 4)).then().statusCode(400);
        submit("STARTED1", List.of(List.of(4), List.of(1, 3), List.of(3), List.of(2), List.of(4))).then().statusCode(400);
        submit("STARTED1", List.of(List.of(0), List.of(1, 3), List.of(3), List.of(2), List.of(4))).then().statusCode(400);
        submit("STARTED1", List.of(List.of(1, 1), List.of(1, 3), List.of(3), List.of(2), List.of(4))).then().statusCode(400);

        assertSoftly(softly -> softly.assertThat(queryAttempt("STARTED1").get("submitted_at")).isNull());
    }

    @Test
    void 시도를_시작한_방문자가_아니면_제출할_수_없고_404를_반환한다() {
        submitAs("STARTED1", "visitor-other", PERFECT_ANSWERS).then().statusCode(404).body("code", equalTo("M003"));

        assertSoftly(softly -> softly.assertThat(queryAttempt("STARTED1").get("submitted_at")).isNull());
    }

    @Test
    void 제출에_방문자_식별값이_없으면_400을_반환한다() {
        given(null).body(Map.of("answers", PERFECT_ANSWERS))
                .post(BASE_PATH + "/attempts/STARTED1/submission")
                .then()
                .statusCode(400);
    }

    @Test
    @ResetsAcceptanceData
    void 서버_계산_시간이_30초_미만이면_순위에서_빼고_닉네임도_등록할_수_없다() {
        setNow(LocalDateTime.of(2026, 11, 28, 12, 0, 29));

        submit("STARTED1", PERFECT_ANSWERS)
                .then()
                .statusCode(200)
                .body("elapsedSeconds", equalTo(29))
                .body("ranked", equalTo(false))
                .body("expectedRank", nullValue())
                .body("participantCount", equalTo(5));

        assertSoftly(softly -> softly.assertThat(queryAttempt("STARTED1").get("ranked")).isEqualTo(false));
        registerNickname("STARTED1", "번개손").then().statusCode(409);
    }

    @Test
    @ResetsAcceptanceData
    void 서버_계산_시간이_정확히_30초면_순위_대상으로_남는다() {
        setNow(LocalDateTime.of(2026, 11, 28, 12, 0, 30));

        submit("STARTED1", PERFECT_ANSWERS)
                .then()
                .statusCode(200)
                .body("ranked", equalTo(true))
                .body("expectedRank", equalTo(1));
    }

    // 닉네임

    @Test
    void 시도를_시작한_방문자가_아니면_닉네임을_등록할_수_없고_404를_반환한다() {
        registerNicknameAs("NONAMEAA", "visitor-other", "책벌레").then().statusCode(404);

        assertSoftly(softly -> softly.assertThat(queryAttempt("NONAMEAA").get("nickname")).isNull());
    }

    @Test
    void 보이지_않는_문자나_전각_공백으로_금칙어를_쪼갠_닉네임은_400을_반환한다() {
        List<String> invalidNicknames = List.of(
                "시\u3000발",
                "시\u200B발",
                "병\u00A0신",
                "책\uFEFF벌레",
                "책\u0007벌레",
                "\u00A0\u00A0\u00A0"
        );
        for (String nickname : invalidNicknames) {
            registerNickname("NONAMEAA", nickname).then().statusCode(400).body("code", equalTo("L003"));
        }

        assertSoftly(softly -> softly.assertThat(queryAttempt("NONAMEAA").get("nickname")).isNull());
    }

    @Test
    @ResetsAcceptanceData
    void 닉네임을_등록하면_순위를_반환하고_랭킹에_나온다() {
        registerNickname("NONAMEAA", "  책벌레 ")
                .then()
                .statusCode(200)
                .body("rank", equalTo(4));

        Map<String, Object> row = queryAttempt("NONAMEAA");
        assertSoftly(softly -> {
            softly.assertThat(row.get("nickname")).isEqualTo("책벌레");
            softly.assertThat(row.get("nickname_registered_at")).isNotNull();
        });
        given(null).get(BASE_PATH + "/ranking")
                .then()
                .body("top.nickname", contains("출근길독서왕", "민지", "빠른제출", "책벌레", "늦은제출"));
    }

    @Test
    @ResetsAcceptanceData
    void 닉네임을_다시_등록하면_이름만_바꾼다() {
        registerNickname("SECONDAA", "새이름")
                .then()
                .statusCode(200)
                .body("rank", equalTo(2));

        assertSoftly(softly -> softly.assertThat(queryAttempt("SECONDAA").get("nickname")).isEqualTo("새이름"));
    }

    @Test
    void 순위_제외_시도나_제출하지_않은_시도는_닉네임을_등록할_수_없다() {
        registerNickname("RETRYAAA", "다시푼사람").then().statusCode(409).body("code", equalTo("L002"));
        registerNickname("STARTED1", "아직푸는중").then().statusCode(409);
    }

    @Test
    void 없는_시도_코드에_닉네임을_등록하면_404를_반환한다() {
        registerNickname("NOTFOUND", "책벌레").then().statusCode(404);
    }

    @Test
    void 금칙어나_주소가_들어가거나_길이가_맞지_않는_닉네임은_400을_반환한다() {
        List<String> invalidNicknames = List.of(
                "시발놈", "개 새끼", "WWW.site", "http링크", "   ", "가", "가".repeat(11),
                "봄봄지기", "운영자", "관리자님"
        );
        for (String nickname : invalidNicknames) {
            registerNickname("NONAMEAA", nickname).then().statusCode(400).body("code", equalTo("L003"));
        }

        assertSoftly(softly -> softly.assertThat(queryAttempt("NONAMEAA").get("nickname")).isNull());
    }

    // 랭킹

    @Test
    void 랭킹은_맞힌_개수_걸린_시간_제출_순으로_정렬하고_닉네임_등록한_순위_대상만_보여준다() {
        useFreshClock();

        given(null).get(BASE_PATH + "/ranking")
                .then()
                .statusCode(200)
                .body("participantCount", equalTo(5))
                .body("top.rank", contains(1, 2, 3, 4))
                .body("top.nickname", contains("출근길독서왕", "민지", "빠른제출", "늦은제출"))
                .body("top.me", contains(false, false, false, false))
                .body("me", nullValue())
                .body("around", empty());
    }

    @Test
    void 닉네임을_등록하지_않은_내_기록은_등록했을_때의_자리에_끼워_넣는다() {
        given(null).queryParam("attemptCode", "NONAMEAA").get(BASE_PATH + "/ranking")
                .then()
                .statusCode(200)
                .body("me.rank", equalTo(4))
                .body("me.nickname", nullValue())
                .body("me.correctCount", equalTo(4))
                .body("me.elapsedSeconds", equalTo(231))
                .body("top.rank", contains(1, 2, 3, 4, 5))
                .body("top.nickname", contains("출근길독서왕", "민지", "빠른제출", null, "늦은제출"))
                .body("top.me", contains(false, false, false, true, false))
                .body("around", empty());
    }

    @Test
    void 닉네임을_등록한_내_기록은_목록에서_me로_표시한다() {
        given(null).queryParam("attemptCode", "SECONDAA").get(BASE_PATH + "/ranking")
                .then()
                .statusCode(200)
                .body("me.rank", equalTo(2))
                .body("me.nickname", equalTo("민지"))
                .body("top.me", contains(false, true, false, false));
    }

    @Test
    void 순위_제외_시도나_없는_코드로_조회하면_me는_null이다() {
        given(null).queryParam("attemptCode", "RETRYAAA").get(BASE_PATH + "/ranking")
                .then()
                .statusCode(200)
                .body("me", nullValue())
                .body("top", hasSize(4));
        given(null).queryParam("attemptCode", "NOTFOUND").get(BASE_PATH + "/ranking")
                .then()
                .statusCode(200)
                .body("me", nullValue());
    }

    @Test
    @AdditionalAcceptanceDataSet(CROWDED_DATA_SET)
    void 내_순위가_20위_밖이면_top은_20명이고_around에_앞뒤_2명과_나를_담는다() {
        useFreshClock();

        given(null).queryParam("attemptCode", "NONAMEAA").get(BASE_PATH + "/ranking")
                .then()
                .statusCode(200)
                .body("participantCount", equalTo(27))
                .body("top", hasSize(20))
                .body("top[0].nickname", equalTo("상위권1"))
                .body("top[19].rank", equalTo(20))
                .body("top.me", not(hasItem(true)))
                .body("me.rank", equalTo(26))
                .body("around.rank", contains(24, 25, 26, 27))
                .body("around.nickname", contains("민지", "빠른제출", null, "늦은제출"))
                .body("around.me", contains(false, false, true, false));
    }

    @Test
    @AdditionalAcceptanceDataSet(HIDDEN_DATA_SET)
    void 숨긴_기록은_참여자_수와_시작한_사람_수와_1등과_랭킹과_다른_사람_순위에서_빠진다() {
        useFreshClock();

        given(null).get(BASE_PATH + "/summary")
                .then()
                .statusCode(200)
                .body("participantCount", equalTo(5))
                .body("challengerCount", equalTo(6))
                .body("topRanker.nickname", equalTo("출근길독서왕"));
        given(null).queryParam("attemptCode", "NONAMEAA").get(BASE_PATH + "/ranking")
                .then()
                .statusCode(200)
                .body("participantCount", equalTo(5))
                .body("me.rank", equalTo(4))
                .body("top.nickname", contains("출근길독서왕", "민지", "빠른제출", null, "늦은제출"));
    }

    @Test
    @AdditionalAcceptanceDataSet(HIDDEN_DATA_SET)
    void 숨긴_기록의_주인은_자기_화면에서만_자기_순위를_본다() {
        given(null).queryParam("attemptCode", "HIDDEN23").get(BASE_PATH + "/ranking")
                .then()
                .statusCode(200)
                .body("me.rank", equalTo(1))
                .body("top.nickname", contains("숨김기록", "출근길독서왕", "민지", "빠른제출", "늦은제출"))
                .body("top.me", contains(true, false, false, false, false));
    }

    @Test
    @ResetsAcceptanceData
    void IPv6는_앞_64비트가_같으면_같은_IP로_세어_시작_횟수를_제한한다() {
        useFreshClock();

        for (int count = 1; count <= 30; count++) {
            givenFrom("2001:db8:abcd:12::" + Integer.toHexString(count))
                    .body(startBody("visitor-ipv6-" + count))
                    .post(BASE_PATH + "/attempts")
                    .then()
                    .statusCode(201);
        }
        givenFrom("2001:0DB8:abcd:0012:ffff:1:2:3").body(startBody("visitor-ipv6-31")).post(BASE_PATH + "/attempts")
                .then()
                .statusCode(429);
        givenFrom("2001:db8:abcd:13::1").body(startBody("visitor-ipv6-other")).post(BASE_PATH + "/attempts")
                .then()
                .statusCode(201);
    }

    @Test
    @ResetsAcceptanceData
    void X_Forwarded_For가_IP_형식이_아니면_접속한_주소로_센다() {
        useFreshClock();

        for (int count = 1; count <= 30; count++) {
            givenFrom("host" + count + ".example.com")
                    .body(startBody("visitor-bad-forwarded-" + count))
                    .post(BASE_PATH + "/attempts")
                    .then()
                    .statusCode(201);
        }
        givenFrom("<script>").body(startBody("visitor-bad-forwarded-31")).post(BASE_PATH + "/attempts")
                .then()
                .statusCode(429);
    }

    // 도전장

    @Test
    void 제출한_시도의_도전장을_조회한다() {
        given(null).get(BASE_PATH + "/challenges/TOPAAAAA")
                .then()
                .statusCode(200)
                .body("nickname", equalTo("출근길독서왕"))
                .body("correctCount", equalTo(5))
                .body("elapsedSeconds", equalTo(172));
        given(null).get(BASE_PATH + "/challenges/NONAMEAA")
                .then()
                .statusCode(200)
                .body("nickname", nullValue())
                .body("correctCount", equalTo(4));
    }

    @Test
    void 제출하지_않았거나_없는_시도의_도전장은_404를_반환한다() {
        given(null).get(BASE_PATH + "/challenges/STARTED1").then().statusCode(404);
        given(null).get(BASE_PATH + "/challenges/NOTFOUND").then().statusCode(404);
    }

    // claim

    @Test
    @ResetsAcceptanceData
    void 로그인하면_그_방문자의_회원_없는_시도에만_회원을_채운다() {
        given(MEMBER_ID).body(Map.of("visitorId", "visitor-claim")).post(BASE_PATH + "/attempts/claim")
                .then()
                .statusCode(204);

        assertSoftly(softly -> {
            softly.assertThat(queryAttempt("CLAIMME1").get("member_id")).isEqualTo(MEMBER_ID);
            softly.assertThat(queryAttempt("CLAIMED2").get("member_id")).isEqualTo(2L);
        });
    }

    @Test
    void 로그인하지_않으면_claim할_수_없다() {
        given(null).body(Map.of("visitorId", "visitor-claim")).post(BASE_PATH + "/attempts/claim")
                .then()
                .statusCode(401);

        assertSoftly(softly -> softly.assertThat(queryAttempt("CLAIMME1").get("member_id")).isNull());
    }

    @Test
    void claim_방문자_식별값이_비면_400을_반환한다() {
        given(MEMBER_ID).body(Map.of("visitorId", " ")).post(BASE_PATH + "/attempts/claim")
                .then()
                .statusCode(400);
    }

    // 도전장 미리보기 HTML

    @Test
    void 도전장_미리보기는_OG_메타와_퀴즈_화면_이동을_담은_HTML이다() {
        String html = getChallengePage("TOPAAAAA");

        assertSoftly(softly -> {
            softly.assertThat(html).contains(
                    "<meta property=\"og:title\" content=\"출근길독서왕님이 문해력 평가 도전장을 보냈어요\">");
            softly.assertThat(html).contains(
                    "<meta property=\"og:description\" content=\"5문제 중 5개 · 2분 52초. "
                            + "만점 기록! 같은 점수면 더 빨리 풀어야 이겨요! 제1회 봄봄 문해력 평가 (5문항·5분)\">");
            softly.assertThat(html).contains(
                    "<meta property=\"og:image\" content=\"https://www.bombom.news/assets/png/literacy/og-challenge-5.png\">");
            softly.assertThat(html).contains(
                    "<meta property=\"og:url\" content=\"https://www.bombom.news/literacy/c/TOPAAAAA\">");
            softly.assertThat(html).contains("<meta name=\"twitter:card\" content=\"summary_large_image\">");
            softly.assertThat(html).contains(
                    "url=https://www.bombom.news/literacy?c=TOPAAAAA&amp;utm_source=literacy_challenge"
                            + "&amp;utm_medium=share&amp;utm_campaign=literacy_quiz_1\">");
            softly.assertThat(html).contains("location.replace(");
        });
    }

    @Test
    void 도전장_미리보기는_닉네임을_escape하고_점수에_맞는_이미지를_쓴다() {
        String html = getChallengePage("XSSNAME1");

        assertSoftly(softly -> {
            softly.assertThat(html).contains("content=\"&lt;script&gt;&quot;&amp;님이 문해력 평가 도전장을 보냈어요\"");
            softly.assertThat(html).doesNotContain("<script>\"&");
            softly.assertThat(html).contains("og-challenge-0.png");
            softly.assertThat(html).contains("5문제 중 0개 · 0분 45초. 1개만 맞혀도 이겨요!");
        });
    }

    @Test
    void 닉네임이_없으면_친구가_보낸_도전장으로_보여준다() {
        String html = getChallengePage("NONAMEAA");

        assertSoftly(softly -> {
            softly.assertThat(html).contains("content=\"친구가 문해력 평가 도전장을 보냈어요\"");
            softly.assertThat(html).contains("한 문제 차이! 만점이면 이겨요!");
            softly.assertThat(html).contains("og-challenge-4.png");
        });
    }

    @Test
    void 없거나_제출하지_않은_코드의_미리보기는_퀴즈_소개로_이동한다() {
        for (String attemptCode : List.of("NOTFOUND", "STARTED1")) {
            String html = getChallengePage(attemptCode);

            assertSoftly(softly -> {
                softly.assertThat(html).contains("<meta property=\"og:title\" content=\"제1회 봄봄 문해력 평가\">");
                softly.assertThat(html).contains("content=\"https://www.bombom.news/assets/png/og-image.png\"");
                softly.assertThat(html).contains("url=https://www.bombom.news/literacy\">");
                softly.assertThat(html).doesNotContain("og-challenge-");
                softly.assertThat(html).doesNotContain(attemptCode);
            });
        }
    }

    private RequestSpecification given(Long memberId) {
        RequestSpecification specification = givenFrom(nextClientIp());
        if (memberId != null) {
            specification.header(AcceptanceTestHeaders.MEMBER_ID, memberId);
        }
        return specification;
    }

    /**
     * 시작 횟수 제한이 테스트끼리 섞이지 않도록 요청마다 다른 클라이언트 IP를 쓴다.
     */
    private RequestSpecification givenFrom(String clientIp) {
        return RestAssured.given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("X-Forwarded-For", "1.1.1.1, " + clientIp);
    }

    private static String nextClientIp() {
        int sequence = IP_SEQUENCE.incrementAndGet();
        return "10.%d.%d.%d".formatted((sequence >> 16) & 255, (sequence >> 8) & 255, sequence & 255);
    }

    private Map<String, Object> startBody(String visitorId) {
        Map<String, Object> body = new HashMap<>();
        body.put("visitorId", visitorId);
        body.put("platform", "WEB");
        return body;
    }

    private Response submit(String attemptCode, List<List<Integer>> answers) {
        return submitAs(attemptCode, ownerOf(attemptCode), answers);
    }

    private Response submitAs(String attemptCode, String visitorId, List<List<Integer>> answers) {
        return given(null).body(Map.of("visitorId", visitorId, "answers", answers))
                .post(BASE_PATH + "/attempts/" + attemptCode + "/submission");
    }

    private Response registerNickname(String attemptCode, String nickname) {
        return registerNicknameAs(attemptCode, ownerOf(attemptCode), nickname);
    }

    private Response registerNicknameAs(String attemptCode, String visitorId, String nickname) {
        return given(null).body(Map.of("visitorId", visitorId, "nickname", nickname))
                .put(BASE_PATH + "/attempts/" + attemptCode + "/nickname");
    }

    private static String ownerOf(String attemptCode) {
        return VISITOR_BY_ATTEMPT_CODE.getOrDefault(attemptCode, "visitor-unknown");
    }

    private String getChallengePage(String attemptCode) {
        return RestAssured.given()
                .get("/literacy/c/" + attemptCode)
                .then()
                .statusCode(200)
                .contentType(ContentType.HTML)
                .header("Cache-Control", containsString("max-age=300"))
                .extract()
                .asString();
    }

    private void setNow(LocalDateTime now) {
        mutableClock.setInstant(now.atZone(SEOUL).toInstant());
    }

    /**
     * 요약·참여자 수의 15초 캐시와 시작 횟수 창이 다른 테스트와 겹치지 않도록 테스트마다 다른 시각을 쓴다.
     */
    private void useFreshClock() {
        setNow(LocalDateTime.of(2031, 1, 1, 0, 0).plusHours(CLOCK_SEQUENCE.incrementAndGet()));
    }

    private Map<String, Object> queryAttempt(String attemptCode) {
        return jdbcTemplate.queryForMap("SELECT * FROM literacy_quiz_attempt WHERE attempt_code = ?", attemptCode);
    }
}
