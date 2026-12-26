package me.bombom.api.v1.league.controller;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import me.bombom.support.acceptance.AcceptanceTest;
import me.bombom.support.acceptance.AcceptanceTestHeaders;
import org.junit.jupiter.api.Test;

@AcceptanceTest("acceptance/league/league-before-open.json")
class LeagueBeforeOpenControllerTest {

    private static final long MEMBER_ID = 1L;

    @Test
    void 아직_연_주가_없으면_처음_열리는_날을_알려_준다() {
        JsonPath response = get("/api/v1/leagues");

        assertSoftly(softly -> {
            softly.assertThat(response.getBoolean("opened")).isFalse();
            softly.assertThat(response.getString("startDate")).isEqualTo("2026-01-05");
            softly.assertThat(response.getString("endDate")).isEqualTo("2026-01-11");
            softly.assertThat(response.getList("tiers")).hasSize(8);
        });
    }

    @Test
    void 아직_연_주가_없으면_내_기록과_지난주_결과가_모두_없다() {
        JsonPath response = get("/api/v1/leagues/me");

        assertSoftly(softly -> {
            softly.assertThat((Object) response.get("record")).isNull();
            softly.assertThat((Object) response.get("lastResult")).isNull();
        });
    }

    private static JsonPath get(String path) {
        return RestAssured.given()
                .accept(ContentType.JSON)
                .header(AcceptanceTestHeaders.MEMBER_ID, MEMBER_ID)
                .when()
                .get(path)
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract()
                .jsonPath();
    }
}
