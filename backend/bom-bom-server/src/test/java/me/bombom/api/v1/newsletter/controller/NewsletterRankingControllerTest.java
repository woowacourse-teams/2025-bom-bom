package me.bombom.api.v1.newsletter.controller;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import java.util.HashMap;
import java.util.Map;
import me.bombom.support.acceptance.AcceptanceTest;
import me.bombom.support.acceptance.AcceptanceTestHeaders;
import me.bombom.support.acceptance.ResetsAcceptanceData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

@AcceptanceTest("acceptance/newsletter/ranking.json")
class NewsletterRankingControllerTest {

    private static final long MEMBER_ID = 1L;
    private static final long NO_BIRTH_DATE_MEMBER_ID = 2L;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void 전체_순위는_로그인하지_않아도_어제와의_변동과_함께_볼_수_있다() {
        JsonPath response = extract(request(null, Map.of("sort", "SUBSCRIBER_COUNT")));

        assertSoftly(softly -> {
            softly.assertThat(response.getString("rankedDate")).isEqualTo("2026-12-28");
            softly.assertThat(response.getList("data.name")).containsExactly("캐릿", "뉴닉", "어피티");
            softly.assertThat(response.getList("data.category")).containsExactly("트렌드", "시사", "트렌드");
            softly.assertThat(response.getList("data.rank")).containsExactly(1, 2, 3);
            softly.assertThat(response.getList("data.rankChange")).containsExactly(1, -1, null);
            softly.assertThat(response.getList("data.isNew")).containsExactly(false, false, true);
            softly.assertThat(response.getList("data.isSubscribed")).containsOnly(false);
        });
    }

    @Test
    void 구독_버튼에_필요한_구독_페이지와_출처를_함께_준다() {
        JsonPath response = extract(request(null, Map.of("sort", "SUBSCRIBER_COUNT", "limit", 1)));

        assertSoftly(softly -> {
            softly.assertThat(response.getString("data[0].subscribeUrl")).isEqualTo("https://letter1.com/subscribe");
            softly.assertThat(response.getString("data[0].source")).isEqualTo("EXTERNAL");
        });
    }

    @Test
    void 생년월일을_등록한_회원은_연령별_순위와_구독_여부를_볼_수_있다() {
        JsonPath response = extract(request(MEMBER_ID, Map.of("sort", "SUBSCRIBER_COUNT", "ageGroup", "AGE30S")));

        assertSoftly(softly -> {
            softly.assertThat(response.getList("data.name")).containsExactly("어피티", "캐릿");
            softly.assertThat(response.getList("data.rank")).containsExactly(1, 1);
            softly.assertThat(response.getList("data.isSubscribed")).containsExactly(true, false);
        });
    }

    @Test
    void 연령별_순위는_로그인하지_않으면_401이고_생년월일이_없으면_403이다() {
        Map<String, Object> query = Map.of("sort", "READ_RATE", "ageGroup", "AGE20S");

        request(null, query).statusCode(401);
        request(NO_BIRTH_DATE_MEMBER_ID, query).statusCode(403);
    }

    @Test
    @ResetsAcceptanceData
    void 방금_생년월일을_등록했으면_바로_연령별_순위를_볼_수_있다() {
        jdbcTemplate.update("UPDATE member SET birth_date = '1999-01-01' WHERE id = ?", NO_BIRTH_DATE_MEMBER_ID);

        request(NO_BIRTH_DATE_MEMBER_ID, Map.of("sort", "READ_RATE", "ageGroup", "AGE20S")).statusCode(200);
    }

    @Test
    void 생년월일이_없는_회원도_전체_순위는_볼_수_있다() {
        request(NO_BIRTH_DATE_MEMBER_ID, Map.of("sort", "READ_RATE")).statusCode(200);
    }

    @Test
    void 영어로_조회하면_번역된_이름을_준다() {
        JsonPath response = extract(request(null, Map.of("sort", "SUBSCRIBER_COUNT", "language", "en", "limit", 1)));

        assertSoftly(softly -> {
            softly.assertThat(response.getList("data.name")).containsExactly("Careet");
            softly.assertThat(response.getList("data.category")).containsExactly("Trends");
        });
    }

    @Test
    @ResetsAcceptanceData
    void 아직_순위를_매기지_않았으면_빈_목록을_준다() {
        jdbcTemplate.update("DELETE FROM newsletter_ranking");

        JsonPath response = extract(request(null, Map.of("sort", "SUBSCRIBER_COUNT")));

        assertSoftly(softly -> {
            softly.assertThat(response.getString("rankedDate")).isNull();
            softly.assertThat(response.getList("data")).isEmpty();
        });
    }

    @ParameterizedTest
    @CsvSource({
            "sort, POPULAR",
            "ageGroup, AGE60PLUS",
            "language, ja",
            "limit, 0",
            "limit, 101"
    })
    void 잘못된_조건은_400이다(String name, String value) {
        Map<String, Object> query = new HashMap<>(Map.of("sort", "SUBSCRIBER_COUNT"));
        query.put(name, value);

        request(MEMBER_ID, query).statusCode(400);
    }

    private static JsonPath extract(ValidatableResponse response) {
        return response.statusCode(200)
                .contentType(ContentType.JSON)
                .extract()
                .jsonPath();
    }

    private static ValidatableResponse request(Long memberId, Map<String, Object> query) {
        RequestSpecification specification = RestAssured.given()
                .accept(ContentType.JSON)
                .queryParams(query);
        if (memberId != null) {
            specification.header(AcceptanceTestHeaders.MEMBER_ID, memberId);
        }
        return specification.when()
                .get("/api/v1/newsletters/ranking")
                .then();
    }
}
