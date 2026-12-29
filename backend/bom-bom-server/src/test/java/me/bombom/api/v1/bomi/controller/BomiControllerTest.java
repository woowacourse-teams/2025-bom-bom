package me.bombom.api.v1.bomi.controller;

import static me.bombom.support.acceptance.AcceptanceTestHeaders.MEMBER_ID;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.ValidatableResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.bombom.support.acceptance.AcceptanceTest;
import me.bombom.support.acceptance.ResetsAcceptanceData;
import org.junit.jupiter.api.Test;

/**
 * seed 아이템(V39.10.1, V39.10.2)을 쓴다. 회원 1은 다독왕 메달(9)만 부여받았다.
 */
@AcceptanceTest({
        "acceptance/common/member.json",
        "acceptance/bomi/bomi.json"
})
class BomiControllerTest {

    private static final long MEMBER_ID_VALUE = 1L;

    @Test
    void 로그인하지_않아도_카탈로그를_조회할_수_있다() {
        JsonPath response = RestAssured.given()
                .accept(ContentType.JSON)
                .when()
                .get("/api/v1/bomi/items")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath();

        assertSoftly(softly -> {
            softly.assertThat(response.getList("id", Long.class)).hasSize(20);
            softly.assertThat(response.getString("find { it.id == 5 }.name")).isEqualTo("기본 연두 스웨터");
            softly.assertThat(response.getString("find { it.id == 5 }.slot")).isEqualTo("TOP");
            softly.assertThat(response.getBoolean("find { it.id == 5 }.isBasic")).isTrue();
            softly.assertThat(response.getBoolean("find { it.id == 5 }.isDefault")).isTrue();
            softly.assertThat(response.getString("find { it.id == 5 }.images[0].pose")).isEqualTo("STANDING");
            softly.assertThat(response.getString("find { it.id == 5 }.images[0].role")).isEqualTo("BASE");
            softly.assertThat(response.getInt("find { it.id == 5 }.images[0].zIndex")).isEqualTo(30);
            softly.assertThat(response.getString("find { it.id == 5 }.images[0].imageUrl"))
                    .isEqualTo("https://bombom-bomi.s3.ap-northeast-2.amazonaws.com/items/top-basic-sweater-v2.avif");
        });
    }

    @Test
    void 저장한_적_없으면_기본_모습과_보유_아이템을_조회한다() {
        JsonPath response = getBomi().statusCode(200).extract().jsonPath();

        assertSoftly(softly -> {
            softly.assertThat(response.getString("pose")).isEqualTo("STANDING");
            softly.assertThat(response.getLong("items.hair")).isEqualTo(11L);
            softly.assertThat(response.getLong("items.face")).isEqualTo(3L);
            softly.assertThat(response.getString("items.neck")).isNull();
            softly.assertThat(response.getList("ownedItemIds", Long.class)).containsExactly(9L);
        });
    }

    @Test
    @ResetsAcceptanceData
    void 저장한_봄이를_조회할_수_있다() {
        updateBomi(body("STANDING", 2L, 4L, 9L)).statusCode(200);

        JsonPath response = getBomi().statusCode(200).extract().jsonPath();

        assertSoftly(softly -> {
            softly.assertThat(response.getString("pose")).isEqualTo("STANDING");
            softly.assertThat(response.getLong("items.hair")).isEqualTo(2L);
            softly.assertThat(response.getLong("items.face")).isEqualTo(4L);
            softly.assertThat(response.getLong("items.neck")).isEqualTo(9L);
        });
    }

    @Test
    void 필수_슬롯이_없으면_400을_반환한다() {
        Map<String, Object> items = items(1L, 3L, null);
        items.remove("shoes");

        String code = updateBomi(body("STANDING", items)).statusCode(400).extract().jsonPath().getString("code");

        assertSoftly(softly -> softly.assertThat(code).isEqualTo("M011"));
    }

    @Test
    void 없앤_봄봄_포즈로_저장하면_400을_반환한다() {
        String code = updateBomi(body("BOMBOM", 1L, 3L, null)).statusCode(400).extract().jsonPath().getString("code");

        assertSoftly(softly -> softly.assertThat(code).isEqualTo("M008"));
    }

    @Test
    void 아이템을_다른_슬롯에_넣으면_400을_반환한다() {
        String code = updateBomi(body("STANDING", 3L, 3L, null)).statusCode(400).extract().jsonPath().getString("code");

        assertSoftly(softly -> softly.assertThat(code).isEqualTo("M001"));
    }

    @Test
    void 없는_아이템이면_400을_반환한다() {
        String code = updateBomi(body("STANDING", 999L, 3L, null)).statusCode(400).extract().jsonPath().getString("code");

        assertSoftly(softly -> softly.assertThat(code).isEqualTo("M001"));
    }

    @Test
    void 보유하지_않은_아이템을_착용하면_403을_반환한다() {
        Map<String, Object> items = items(1L, 3L, null);
        items.put("back", 10L);

        String code = updateBomi(body("STANDING", items)).statusCode(403).extract().jsonPath().getString("code");

        assertSoftly(softly -> softly.assertThat(code).isEqualTo("A001"));
    }

    @Test
    void 로그인하지_않으면_내_봄이를_조회할_수_없다() {
        RestAssured.given()
                .accept(ContentType.JSON)
                .when()
                .get("/api/v1/members/me/bomi")
                .then()
                .statusCode(401);
    }

    @Test
    @ResetsAcceptanceData
    void 새_아이템을_조회하고_확인_처리하면_더_이상_새_아이템이_아니다() {
        JsonPath before = getNewItems().statusCode(200).extract().jsonPath();

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header(MEMBER_ID, MEMBER_ID_VALUE)
                .body(Map.of("itemIds", List.of(9L)))
                .when()
                .post("/api/v1/members/me/bomi/new-items/check")
                .then()
                .statusCode(204);
        JsonPath after = getNewItems().statusCode(200).extract().jsonPath();

        assertSoftly(softly -> {
            softly.assertThat(before.getList("itemIds", Long.class)).containsExactly(9L);
            softly.assertThat(after.getList("itemIds", Long.class)).isEmpty();
        });
    }

    @Test
    void 확인_처리할_아이템이_없으면_400을_반환한다() {
        RestAssured.given()
                .contentType(ContentType.JSON)
                .header(MEMBER_ID, MEMBER_ID_VALUE)
                .body(Map.of("itemIds", List.of()))
                .when()
                .post("/api/v1/members/me/bomi/new-items/check")
                .then()
                .statusCode(400);
    }

    private static ValidatableResponse getNewItems() {
        return RestAssured.given()
                .accept(ContentType.JSON)
                .header(MEMBER_ID, MEMBER_ID_VALUE)
                .when()
                .get("/api/v1/members/me/bomi/new-items")
                .then();
    }

    private static ValidatableResponse getBomi() {
        return RestAssured.given()
                .accept(ContentType.JSON)
                .header(MEMBER_ID, MEMBER_ID_VALUE)
                .when()
                .get("/api/v1/members/me/bomi")
                .then();
    }

    private static ValidatableResponse updateBomi(Map<String, Object> body) {
        return RestAssured.given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header(MEMBER_ID, MEMBER_ID_VALUE)
                .body(body)
                .when()
                .put("/api/v1/members/me/bomi")
                .then();
    }

    private static Map<String, Object> body(String pose, Long hair, Long face, Long neck) {
        return body(pose, items(hair, face, neck));
    }

    private static Map<String, Object> body(String pose, Map<String, Object> items) {
        Map<String, Object> body = new HashMap<>();
        body.put("pose", pose);
        body.put("items", items);
        return body;
    }

    private static Map<String, Object> items(Long hair, Long face, Long neck) {
        Map<String, Object> items = new HashMap<>();
        items.put("hair", hair);
        items.put("face", face);
        items.put("top", 5L);
        items.put("bottom", 6L);
        items.put("shoes", 7L);
        items.put("neck", neck);
        return items;
    }
}
