package me.bombom.api.v1.newsletter.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.hamcrest.Matchers.equalTo;

import io.restassured.http.ContentType;
import io.restassured.RestAssured;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import me.bombom.support.time.MutableClock;
import me.bombom.support.acceptance.AdditionalAcceptanceDataSet;
import me.bombom.support.acceptance.AcceptanceTest;
import me.bombom.support.acceptance.AcceptanceTestHeaders;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;

@AcceptanceTest("acceptance/newsletter/get-newsletters.json")
class NewsletterControllerTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 6, 21);
    private static final long MEMBER_ID = 1L;

    @Autowired
    private MutableClock clock;

    @BeforeEach
    void setUp() {
        clock.setDate(TODAY);
    }

    @Test
    @AdditionalAcceptanceDataSet("acceptance/newsletter/translated-name.json")
    void 카테고리_번역이_비었거나_없으면_원래_이름을_반환한다() {
        RestAssured.get("/api/v1/newsletters/categories?language=en").then()
                .statusCode(200)
                .body("id", equalTo(List.of(1, 2, 3)))
                .body("originalName", equalTo(List.of("경제", "테크", "푸드")))
                .body("name", equalTo(List.of("Economy", "테크", "푸드")));
        RestAssured.get("/api/v1/newsletters/categories").then()
                .statusCode(200)
                .body("name", equalTo(List.of("경제", "테크", "푸드")));
        RestAssured.get("/api/v1/newsletters/categories?language=fr").then().statusCode(400);
    }

    @Test
    @AdditionalAcceptanceDataSet("acceptance/newsletter/translated-name.json")
    void 영어_목록에서_이름만_번역된_뉴스레터는_한국어_설명을_반환한다() {
        var result = requestNewsletters(Map.of("language", "en"), false);

        assertThat(newsletters(result))
                .filteredOn(newsletter -> Integer.valueOf(1).equals(newsletter.get("newsletterId")))
                .singleElement()
                .satisfies(newsletter -> {
                    assertThat(newsletter.get("name")).isEqualTo("News Pick");
                    assertThat(newsletter.get("category")).isEqualTo("Economy");
                    assertThat(newsletter.get("description")).isEqualTo("설명");
                });
    }

    @Test
    @AdditionalAcceptanceDataSet("acceptance/newsletter/translated-name.json")
    void 영어_상세에서_이름만_번역된_뉴스레터는_한국어_설명을_반환한다() {
        RestAssured.given()
                .queryParam("language", "en")
                .when()
                .get("/api/v1/newsletters/{id}", 1)
                .then()
                .statusCode(200)
                .body("name", equalTo("News Pick"))
                .body("categoryId", equalTo(1))
                .body("category", equalTo("Economy"))
                .body("description", equalTo("설명"));
    }

    @ParameterizedTest
    @CsvSource({
            "/api/v1/newsletters, ja",
            "/api/v1/newsletters/1, ja",
            "/api/v1/newsletters, EN",
            "/api/v1/newsletters/1, EN"
    })
    void 지원하지_않는_언어_코드로_조회하면_400을_반환한다(String path, String language) {
        RestAssured.given()
                .queryParam("language", language)
                .when()
                .get(path)
                .then()
                .statusCode(400);
    }

    @Test
    void 비로그인_사용자는_전체_뉴스레터를_구독하지_않은_상태로_조회한다() {
        Map<String, Object> result = requestNewsletters(Map.of(), false);
        List<Map<String, Object>> newsletters = newsletters(result);

        assertSoftly(softly -> {
            softly.assertThat(newsletters).hasSize(4);
            softly.assertThat(newsletters).extracting(newsletter -> newsletter.get("isSubscribed"))
                    .containsOnly(false);
            softly.assertThat(newsletters).extracting(newsletter -> newsletter.get("source"))
                    .containsOnly("EXTERNAL");
        });
    }

    @Test
    void 로그인_사용자는_구독_여부와_함께_뉴스레터를_조회한다() {
        Map<String, Object> result = requestNewsletters(Map.of(), true);

        assertThat(newsletters(result)).extracting(newsletter -> newsletter.get("isSubscribed"))
                .contains(true);
    }

    @Test
    void 뉴스레터_상세와_구독_여부를_조회한다() {
        Map<String, Object> result = requestNewsletterDetail(1, true);

        assertSoftly(softly -> {
            softly.assertThat(result.get("name")).isEqualTo("뉴스픽");
            softly.assertThat(result.get("description")).isEqualTo("설명");
            softly.assertThat(result.get("isSubscribed")).isEqualTo(true);
        });
    }

    @Test
    void 존재하지_않는_뉴스레터_상세는_404를_반환한다() {
        RestAssured.given()
                .accept(ContentType.JSON)
                .when()
                .get("/api/v1/newsletters/{id}", 99999)
                .then()
                .statusCode(404);
    }

    @Test
    void includeSuspended가_false이면_휴재와_폐간을_제외한다() {
        Map<String, Object> result = requestNewsletters(Map.of(), false);

        assertThat(newsletters(result)).extracting(newsletter -> newsletter.get("newsletterId"))
                .doesNotContain(5, 6);
    }

    @Test
    void includeSuspended가_true이면_최근_휴재만_포함한다() {
        Map<String, Object> result = requestNewsletters(Map.of("includeSuspended", true), false);

        assertThat(newsletters(result)).extracting(newsletter -> newsletter.get("newsletterId"))
                .contains(7)
                .doesNotContain(8);
    }

    @Test
    @AdditionalAcceptanceDataSet("acceptance/newsletter/translated-name.json")
    void 한국_발행_뉴스레터를_영어로_조회한다() {
        var result = requestNewsletters(Map.of("language", "en", "publicationCountry", "KR"), false);

        assertThat(newsletters(result)).extracting(n -> n.get("newsletterId")).containsExactlyInAnyOrder(1, 4);
        assertThat(newsletters(result)).extracting(n -> n.get("publicationCountry")).containsOnly("KR");
        assertThat(newsletters(result)).extracting(n -> n.get("name")).contains("News Pick");
    }

    @ParameterizedTest
    @CsvSource({"US, 3", "GB, 2"})
    void 지정한_국가에서_발행한_뉴스레터만_조회한다(String country, int newsletterId) {
        var result = requestNewsletters(Map.of("publicationCountry", country), false);

        assertThat(newsletters(result)).extracting(n -> n.get("newsletterId")).containsExactly(newsletterId);
    }

    @Test
    void 발행_국가로_카테고리를_좁히고_선택한_카테고리의_뉴스레터만_반환한다() {
        RestAssured.get("/api/v1/newsletters?publicationCountry=US&categoryId=3").then()
                .statusCode(200)
                .body("categories.id", equalTo(List.of(3)))
                .body("newsletters.newsletterId", equalTo(List.of(3)))
                .body("newsletters.publicationCountry", equalTo(List.of("US")));
    }

    @Test
    void 발행_국가_필터를_생략하면_모든_국가의_뉴스레터를_조회한다() {
        assertThat(newsletters(requestNewsletters(Map.of(), false)))
                .extracting(n -> n.get("publicationCountry"))
                .containsExactlyInAnyOrder("KR", "GB", "US", "KR");
    }

    @Test
    void 발행_국가를_지정하지_않고_등록한_뉴스레터의_기본값은_한국이다() {
        assertThat(requestNewsletterDetail(4, false)).containsEntry("publicationCountry", "KR");
        assertThat(requestNewsletterDetail(2, false)).containsEntry("publicationCountry", "GB");
    }

    @Test
    void 선택한_카테고리에_해당_발행_국가가_없으면_뉴스레터_목록이_비어_있다() {
        var result = requestNewsletters(Map.of("publicationCountry", "US", "categoryId", 1), false);

        assertThat(newsletters(result)).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({"ZZ", "kr", "en-US", "KOR", "''"})
    void 잘못된_발행_국가_코드로_조회하면_400을_반환한다(String country) {
        RestAssured.given()
                .queryParam("publicationCountry", country)
                .get("/api/v1/newsletters")
                .then()
                .statusCode(400)
                .body("code", equalTo("M008"));
    }

    @Test
    void categoryId로_뉴스레터를_필터링한다() {
        Map<String, Object> result = requestNewsletters(Map.of("categoryId", 3), false);
        List<Map<String, Object>> newsletters = newsletters(result);

        assertSoftly(softly -> {
            softly.assertThat(newsletters).hasSize(2);
            softly.assertThat(newsletters).extracting(newsletter -> newsletter.get("categoryId"))
                    .containsOnly(3);
        });
    }

    @Test
    @AdditionalAcceptanceDataSet("acceptance/newsletter/additional-without-count.json")
    void 구독자_수_집계가_없는_뉴스레터도_조회한다() {
        Map<String, Object> result = requestNewsletters(Map.of(), false);

        assertThat(newsletters(result)).extracting(newsletter -> newsletter.get("newsletterId"))
                .contains(9);
    }

    @Test
    void 존재하지_않는_회원_헤더여도_공개_목록을_반환한다() {
        Map<String, Object> result = requestNewsletters(Map.of(), 999_999L);

        assertSoftly(softly -> {
            softly.assertThat(newsletters(result)).hasSize(4);
            softly.assertThat(newsletters(result)).extracting(newsletter -> newsletter.get("newsletterId"))
                    .doesNotContain(5, 6, 7, 8, 9);
        });
    }

    private static Map<String, Object> requestNewsletters(Map<String, ?> query, boolean authenticated) {
        var request = RestAssured.given()
                .accept(ContentType.JSON)
                .queryParams(query);
        if (authenticated) {
            request.header(AcceptanceTestHeaders.MEMBER_ID, MEMBER_ID);
        }
        return request.when()
                .get("/api/v1/newsletters")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract()
                .jsonPath()
                .getMap("$");
    }

    private static Map<String, Object> requestNewsletters(Map<String, ?> query, long memberId) {
        return RestAssured.given()
                .accept(ContentType.JSON)
                .queryParams(query)
                .header(AcceptanceTestHeaders.MEMBER_ID, memberId)
                .when()
                .get("/api/v1/newsletters")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract()
                .jsonPath()
                .getMap("$");
    }

    private static Map<String, Object> requestNewsletterDetail(long newsletterId, boolean authenticated) {
        var request = RestAssured.given()
                .accept(ContentType.JSON);
        if (authenticated) {
            request.header(AcceptanceTestHeaders.MEMBER_ID, MEMBER_ID);
        }
        return request.when()
                .get("/api/v1/newsletters/{id}", newsletterId)
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract()
                .jsonPath()
                .getMap("$");
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> newsletters(Map<String, Object> result) {
        return (List<Map<String, Object>>) result.get("newsletters");
    }
}
