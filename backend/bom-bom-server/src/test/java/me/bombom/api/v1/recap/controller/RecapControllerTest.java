package me.bombom.api.v1.recap.controller;

import static me.bombom.support.acceptance.AcceptanceTestHeaders.MEMBER_ID;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;

import io.restassured.RestAssured;
import io.restassured.response.ValidatableResponse;
import java.time.LocalDate;
import me.bombom.support.acceptance.AcceptanceTest;
import me.bombom.support.acceptance.AdditionalAcceptanceDataSet;
import me.bombom.support.acceptance.ResetsAcceptanceData;
import me.bombom.support.time.MutableClock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

@AcceptanceTest("acceptance/recap/recap.json")
class RecapControllerTest {

    private static final String PATH = "/api/v1/members/me/recaps";

    @BeforeEach
    void setUp(@Autowired MutableClock clock) {
        clock.setDate(LocalDate.of(2026, 12, 28));
    }

    @Test
    @AdditionalAcceptanceDataSet("acceptance/recap/cutoff.json")
    void 종료일의_마지막_초까지_집계하고_다음날_자정은_제외한다() {
        get("", "2026-01-01", "2026-12-26").statusCode(200)
                .body("reading.articleCount", equalTo(12))
                .body("reading.monthly[11].readCount", equalTo(2))
                .body("bookmarks.count", equalTo(3))
                .body("bookmarks.articles.articleId", contains(3, 2, 1))
                .body("highlights.title", contains("글 2", "글 3"))
                .body("highlights.highlightedOn", contains("2026-12-25", "2026-12-26"))
                .body("highlights.text", contains("문장 2", "문장 3"));

        get("", "2026-01-01", "2026-12-27").statusCode(200)
                .body("reading.articleCount", equalTo(13))
                .body("bookmarks.count", equalTo(4))
                .body("bookmarks.articles.articleId", contains(4, 3, 2))
                .body("highlights.text", contains("문장 3", "문장 4"));
    }

    @Test
    @AdditionalAcceptanceDataSet("acceptance/recap/cutoff.json")
    void 다른_회원의_한_편은_노출_조건과_보관함에_포함하지_않는다() {
        get("/visibility", "2026-02-04", "2026-12-26").statusCode(200).body(equalTo("false"));
        get("", "2026-02-04", "2026-12-26").statusCode(404).body("code", equalTo("M003"));
        get("", "2026-02-03", "2026-12-26").statusCode(200)
                .body("reading.articleCount", equalTo(10))
                .body("bookmarks.count", equalTo(3))
                .body("highlights.articleId", contains(2, 3));
    }

    @Test
    @AdditionalAcceptanceDataSet("acceptance/newsletter/translated-name.json")
    void 번역이_있는_뉴스레터만_영문으로_표시하고_동률_순서와_편수를_유지한다() {
        get("", "2026-02-01", "2026-02-28").statusCode(200)
                .body("reading.topNewsletters.name", contains("뉴스픽", "IT타임즈"));
        get("?language=en", "2026-02-01", "2026-02-28").statusCode(200)
                .body("reading.categories.name", contains("Economy", "테크"))
                .body("reading.categories.readCount", contains(5, 5))
                .body("reading.topNewsletters.name", contains("News Pick", "IT타임즈"))
                .body("reading.topNewsletters.newsletterId", contains(1, 2))
                .body("reading.topNewsletters.readCount", contains(5, 5))
                .body("reading.articleCount", equalTo(10));
    }

    @Test
    @ResetsAcceptanceData
    void 영어_리캡에서_기타와_미분류_기록을_한_항목으로_합산한다(@Autowired JdbcTemplate jdbc) {
        jdbc.update("UPDATE category SET name = '기타' WHERE id = 2");
        jdbc.update("INSERT INTO category_translation (category_id, language, name) VALUES (2, 'en', 'Other')");
        jdbc.update("UPDATE article_read_history SET category_id = 99 WHERE article_id = 2");

        get("?language=en", "2026-02-01", "2026-02-28").statusCode(200)
                .body("reading.categories.name", contains("경제", "Other"))
                .body("reading.categories.readCount", contains(4, 6));
    }

    @Test
    void 지원하지_않는_리캡_언어는_거절한다() {
        get("?language=fr", "2026-02-01", "2026-02-28").statusCode(400);
    }

    @Test
    void 보관함에_저장한_글과_문장이_없으면_빈_목록을_반환한다() {
        get("", "2026-02-01", "2026-02-28").statusCode(200)
                .body("bookmarks.count", equalTo(0))
                .body("bookmarks.articles", empty())
                .body("highlights", empty());
    }

    @Test
    @ResetsAcceptanceData
    void 읽은_편수가_같으면_뉴스레터_ID_순으로_세_개만_보여준다(@Autowired JdbcTemplate jdbc) {
        jdbc.update("UPDATE article_read_history SET newsletter_id = MOD(id, 5) + 1");
        get("", "2026-02-01", "2026-02-28").statusCode(200)
                .body("reading.newsletterCount", equalTo(5))
                .body("reading.topNewsletters.newsletterId", contains(1, 2, 3))
                .body("reading.topNewsletters.readCount", contains(2, 2, 2));
    }

    @Test
    void 가입_한_달과_열_편_조건을_각각_검사한다() {
        get("/visibility", "2026-02-01", "2026-02-27").statusCode(200).body(equalTo("false"));
        get("/visibility", "2026-02-02", "2026-02-28").statusCode(200).body(equalTo("false"));
        get("/visibility", "2026-02-01", "2026-02-28").statusCode(200).body(equalTo("true"));
        get("", "2026-02-02", "2026-02-28").statusCode(404).body("code", equalTo("M003"));
        get("", "2026-02-01", "2026-02-28").statusCode(200)
                .body("challenge", not(hasKey("status")))
                .body("challenge.participatedCount", equalTo(0))
                .body("challenge.completedCount", equalTo(0))
                .body("challenge.attendanceDays", equalTo(0))
                .body("challenge.averageAttendanceRate", equalTo(0))
                .body("challenge.medals", empty());
    }

    @Test
    void 배지_없는_수료도_월별_기록과_보관함과_함께_조회한다() {
        get("", "2026-02-01", "2026-06-30").statusCode(200)
                .body("reading.articleCount", equalTo(10))
                .body("reading.monthly.readCount", contains(10, 0, 0, 0, 0))
                .body("reading.categories.readCount", contains(5, 5))
                .body("reading.topNewsletters.newsletterId", contains(1, 2))
                .body("bookmarks.articles.articleId", contains(1))
                .body("highlights.articleId", contains(1))
                .body("challenge.completedCount", equalTo(1))
                .body("challenge.attendanceDays", equalTo(8))
                .body("challenge.medals", empty())
                .body("challenge.averageAttendanceRate", equalTo(90));
    }

    @Test
    @ResetsAcceptanceData
    void 삭제된_매체와_분류의_읽기_이력은_리캡에만_대체_표시한다(@Autowired JdbcTemplate jdbc) {
        jdbc.update("UPDATE article_read_history SET newsletter_id = 99, category_id = 99 WHERE newsletter_id = 2");
        get("", "2026-02-01", "2026-02-28").statusCode(200)
                .body("reading.newsletterCount", equalTo(2))
                .body("reading.topNewsletters.name", contains("뉴스픽", "뉴스레터"))
                .body("reading.categories.name", contains("경제", "기타"))
                .body("reading.categories.readCount", contains(5, 5));

        RestAssured.given().header(MEMBER_ID, 1L)
                .queryParam("year", 2026).queryParam("month", 2).queryParam("limit", 3)
                .get("/api/v1/members/me/reading/dashboard").then().statusCode(200)
                .body("frequentReadNewsletters.name", contains("뉴스픽"));
    }

    @Test
    void 마감일_이후의_출석과_보호일을_실제_출석에서_제외한다() {
        get("", "2026-02-01", "2026-05-05").statusCode(200)
                .body("challenge.participatedCount", equalTo(1))
                .body("challenge.completedCount", equalTo(0))
                .body("challenge.attendanceDays", equalTo(1))
                .body("challenge.averageAttendanceRate", equalTo(0))
                .body("challenge.medals", empty());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "startDate=&endDate=2026-01-03",
            "startDate=2026-01-01&endDate=",
            "startDate=2026-01-01&startDate=2026-01-02&endDate=2026-01-03",
            "startDate=2026-01-01&endDate=2026-01-03&endDate=2026-01-03",
            "startDate=2026-01-01",
            "endDate=2026-01-03",
            "startDate=2026-1-01&endDate=2026-01-03",
            "startDate=2026-02-29&endDate=2026-03-01"
    })
    void 노출_여부와_상세_조회에서_잘못된_날짜를_거절한다(String query) {
        for (String path : new String[]{PATH, PATH + "/visibility"}) {
            RestAssured.given().header(MEMBER_ID, 1L)
                    .get(query.isEmpty() ? path : path + "?" + query)
                    .then().statusCode(400).body("code", equalTo("M001"));
        }
    }

    @Test
    @AdditionalAcceptanceDataSet("acceptance/recap/failed.json")
    void 미수료한_챌린지도_실제_출석일에_포함한다() {
        get("", "2026-02-01", "2026-03-06").statusCode(200)
                .body("challenge.participatedCount", equalTo(1))
                .body("challenge.completedCount", equalTo(0))
                .body("challenge.attendanceDays", equalTo(1));
    }

    @Test
    @AdditionalAcceptanceDataSet("acceptance/recap/failed.json")
    void 같은_날_여러_챌린지에_출석해도_하루로_센다(@Autowired JdbcTemplate jdbc) {
        jdbc.update("UPDATE challenge SET start_date = '2026-05-01', end_date = '2026-05-15' WHERE id = 4");
        jdbc.update("UPDATE challenge_daily_result SET date = '2026-05-04' WHERE participant_id = 4");
        get("", "2026-02-01", "2026-06-30").statusCode(200)
                .body("challenge.participatedCount", equalTo(2))
                .body("challenge.attendanceDays", equalTo(8));
    }

    @Test
    void 집계_종료일에_끝난_챌린지까지_수료에_포함한다() {
        get("", "2026-02-01", "2026-05-14").statusCode(200)
                .body("challenge.completedCount", equalTo(0));
        get("", "2026-02-01", "2026-05-15").statusCode(200)
                .body("challenge.completedCount", equalTo(1));
    }

    @Test
    @AdditionalAcceptanceDataSet("acceptance/recap/failed.json")
    void 미수료는_참여와_출석에만_포함하고_평균은_수료한_건으로_계산한다() {
        get("", "2026-02-01", "2026-06-30").statusCode(200)
                .body("challenge.participatedCount", equalTo(2))
                .body("challenge.completedCount", equalTo(1))
                .body("challenge.attendanceDays", equalTo(9))
                .body("challenge.averageAttendanceRate", equalTo(90));
    }

    @Test
    @ResetsAcceptanceData
    void 회원과_챌린지가_일치하는_발급_배지만_표시한다(@Autowired JdbcTemplate jdbc) {
        jdbc.update("""
                INSERT INTO badge (member_id, badge_category, challenge_id, badge_grade)
                VALUES (1, 'CHALLENGE', 1, 'BRONZE'), (2, 'CHALLENGE', 1, 'GOLD'), (1, 'CHALLENGE', 2, 'GOLD')
                """);
        get("", "2026-02-01", "2026-06-30").statusCode(200)
                .body("challenge.medals.grade", contains("BRONZE"))
                .body("challenge.averageAttendanceRate", equalTo(90));
    }

    @Test
    void 세션_없이는_조회할_수_없다() {
        RestAssured.get(PATH + "?startDate=2026-01-01&endDate=2026-03-31").then().statusCode(401);
    }

    private ValidatableResponse get(String suffix, String start, String end) {
        return RestAssured.given().header(MEMBER_ID, 1L).queryParam("startDate", start).queryParam("endDate", end)
                .get(PATH + suffix).then();
    }
}
