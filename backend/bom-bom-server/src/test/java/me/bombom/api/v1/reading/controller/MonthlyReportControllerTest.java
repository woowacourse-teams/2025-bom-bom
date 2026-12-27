package me.bombom.api.v1.reading.controller;

import static me.bombom.support.acceptance.AcceptanceTestHeaders.MEMBER_ID;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.hamcrest.Matchers.contains;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.util.List;
import java.util.Map;
import me.bombom.support.acceptance.AcceptanceTest;
import me.bombom.support.acceptance.AdditionalAcceptanceDataSet;
import org.junit.jupiter.api.Test;

@AcceptanceTest({
        "acceptance/common/member.json",
        "acceptance/reading/monthly-report.json"
})
class MonthlyReportControllerTest {

    private static final long MEMBER_ID_VALUE = 1L;

    @Test
    @AdditionalAcceptanceDataSet("acceptance/newsletter/translated-name.json")
    void 월별_카테고리_통계는_번역해도_순서와_편수를_유지한다() {
        RestAssured.given()
                .header(MEMBER_ID, MEMBER_ID_VALUE)
                .queryParams(Map.of("year", 2026, "month", 6, "language", "en"))
                .when()
                .get("/api/v1/members/me/category-stats")
                .then()
                .statusCode(200)
                .body("categories.id", contains(2, 1))
                .body("categories.name", contains("테크", "Economy"))
                .body("categories.count", contains(2, 1));
    }

    @Test
    void 월간_읽기_캘린더를_조회한다() {
        List<Map<String, Object>> response = getReadingCalendar(2026, 6);

        assertSoftly(softly -> {
            softly.assertThat(response).hasSize(30);
            softly.assertThat(response.get(0).get("date")).isEqualTo("2026-06-01");
            softly.assertThat(response.get(0).get("read")).isEqualTo(true);
            softly.assertThat(response.get(0).get("readCount")).isEqualTo(2);
            softly.assertThat(response.get(1).get("date")).isEqualTo("2026-06-02");
            softly.assertThat(response.get(1).get("read")).isEqualTo(true);
            softly.assertThat(response.get(1).get("readCount")).isEqualTo(1);
            softly.assertThat(response.get(2).get("date")).isEqualTo("2026-06-03");
            softly.assertThat(response.get(2).get("read")).isEqualTo(false);
            softly.assertThat(response.get(2).get("readCount")).isEqualTo(0);
        });
    }

    @Test
    void 월간_읽기_대시보드를_조회한다() {
        Map<String, Object> response = getReadingDashboard(2026, 6, 1);
        List<Map<String, Object>> frequentReadNewsletters = frequentReadNewsletters(response);

        assertSoftly(softly -> {
            softly.assertThat(response.get("readArticleCount")).isEqualTo(3);
            softly.assertThat(response.get("readArticleChangeRate")).isEqualTo(50.0F);
            softly.assertThat(response.get("readArticleChangeDirection")).isEqualTo("UP");
            softly.assertThat(response.get("bookmarkCount")).isEqualTo(2);
            softly.assertThat(frequentReadNewsletters).hasSize(1);
            softly.assertThat(frequentReadNewsletters.getFirst().get("rank")).isEqualTo(1);
            softly.assertThat(frequentReadNewsletters.getFirst().get("newsletterId")).isEqualTo(2);
            softly.assertThat(frequentReadNewsletters.getFirst().get("name")).isEqualTo("IT타임즈");
            softly.assertThat(frequentReadNewsletters.getFirst().get("readCount")).isEqualTo(2);
        });
    }

    @Test
    @AdditionalAcceptanceDataSet("acceptance/newsletter/translated-name.json")
    void 대시보드에서_언어에_따라_이름만_바꾸고_순위와_읽은_편수를_유지한다() {
        authenticatedRequest()
                .queryParams(Map.of("year", 2026, "month", 6, "limit", 2, "language", "en"))
                .get("/api/v1/members/me/reading/dashboard")
                .then().statusCode(200)
                .body("frequentReadNewsletters.name", contains("IT타임즈", "News Pick"))
                .body("frequentReadNewsletters.rank", contains(1, 2))
                .body("frequentReadNewsletters.readCount", contains(2, 1));

        authenticatedRequest()
                .queryParams(Map.of("year", 2026, "month", 6, "limit", 2, "language", "ko"))
                .get("/api/v1/members/me/reading/dashboard")
                .then().statusCode(200)
                .body("frequentReadNewsletters.name", contains("IT타임즈", "뉴스픽"));
    }

    @Test
    void 지원하지_않는_대시보드_언어는_거절한다() {
        authenticatedRequest()
                .queryParams(Map.of("year", 2026, "month", 6, "limit", 2, "language", "fr"))
                .get("/api/v1/members/me/reading/dashboard")
                .then().statusCode(400);
    }

    private static List<Map<String, Object>> getReadingCalendar(int year, int month) {
        return authenticatedRequest()
                .queryParam("year", year)
                .queryParam("month", month)
                .when()
                .get("/api/v1/members/me/reading/calendar")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract()
                .jsonPath()
                .getList("$");
    }

    private static Map<String, Object> getReadingDashboard(int year, int month, int limit) {
        return authenticatedRequest()
                .queryParam("year", year)
                .queryParam("month", month)
                .queryParam("limit", limit)
                .when()
                .get("/api/v1/members/me/reading/dashboard")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract()
                .jsonPath()
                .getMap("$");
    }

    private static io.restassured.specification.RequestSpecification authenticatedRequest() {
        return RestAssured.given()
                .accept(ContentType.JSON)
                .header(MEMBER_ID, MEMBER_ID_VALUE);
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> frequentReadNewsletters(Map<String, Object> response) {
        return (List<Map<String, Object>>) response.get("frequentReadNewsletters");
    }
}
