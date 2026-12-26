package me.bombom.api.v1.inquiry.controller;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import java.util.List;
import java.util.Map;
import me.bombom.support.acceptance.AcceptanceTest;
import me.bombom.support.acceptance.AcceptanceTestHeaders;
import me.bombom.support.acceptance.ResetsAcceptanceData;
import org.junit.jupiter.api.Test;

@AcceptanceTest("acceptance/inquiry/rooms.json")
class InquiryRoomControllerTest {

    @Test
    @ResetsAcceptanceData
    void 회원이_첫_메시지와_함께_문의_채팅방을_생성한다() {
        List<String> imageUrls = uploadImages(1, 1);

        Map<String, Object> result = RestAssured.given()
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON)
                .header(AcceptanceTestHeaders.MEMBER_ID, 1)
                .body(Map.of(
                        "categoryId", 1,
                        "content", "첫 문의입니다",
                        "imageUrls", imageUrls
                ))
                .when()
                .post("/api/v1/inquiries/rooms")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getMap("$");

        Map<String, Object> lastMessage = (Map<String, Object>) result.get("lastMessage");
        assertSoftly(softly -> {
            softly.assertThat(result.get("categoryId")).isEqualTo(1);
            softly.assertThat(result.get("status")).isEqualTo("UNCONFIRMED");
            softly.assertThat(lastMessage.get("content")).isEqualTo("첫 문의입니다");
            softly.assertThat(lastMessage.get("senderType")).isEqualTo("USER");
        });
    }

    @Test
    @ResetsAcceptanceData
    void 비회원이_X_Guest_Id_헤더로_문의_채팅방을_생성한다() {
        Map<String, Object> result = RestAssured.given()
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON)
                .header("X-Guest-Id", "2cf82d31-86ff-4c50-b4f8-e9ffa717d3d6")
                .body(Map.of("categoryId", 1, "content", "문의합니다"))
                .when()
                .post("/api/v1/inquiries/rooms")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getMap("$");

        assertSoftly(softly -> {
            softly.assertThat(result.get("categoryId")).isEqualTo(1);
            softly.assertThat(result.get("status")).isEqualTo("UNCONFIRMED");
        });
    }

    @Test
    void 회원도_비회원도_아니면_채팅방을_생성할_수_없다() {
        RestAssured.given()
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON)
                .body(Map.of("categoryId", 1, "content", "문의합니다"))
                .when()
                .post("/api/v1/inquiries/rooms")
                .then()
                .statusCode(400);
    }

    @Test
    void 존재하지_않는_카테고리로는_채팅방을_생성할_수_없다() {
        RestAssured.given()
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON)
                .header(AcceptanceTestHeaders.MEMBER_ID, 1)
                .body(Map.of("categoryId", 999, "content", "문의합니다"))
                .when()
                .post("/api/v1/inquiries/rooms")
                .then()
                .statusCode(404);
    }

    @Test
    void 내용과_이미지가_모두_없으면_채팅방을_생성할_수_없다() {
        RestAssured.given()
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON)
                .header(AcceptanceTestHeaders.MEMBER_ID, 1)
                .body(Map.of("categoryId", 1, "content", "", "imageUrls", List.of()))
                .when()
                .post("/api/v1/inquiries/rooms")
                .then()
                .statusCode(400);
    }

    @Test
    @ResetsAcceptanceData
    void 카테고리_없이도_채팅방을_생성한다() {
        Map<String, Object> result = RestAssured.given()
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON)
                .header(AcceptanceTestHeaders.MEMBER_ID, 1)
                .body(Map.of("content", "문의합니다"))
                .when()
                .post("/api/v1/inquiries/rooms")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getMap("$");

        assertSoftly(softly -> {
            softly.assertThat(result).containsEntry("categoryId", null);
            softly.assertThat(result.get("status")).isEqualTo("UNCONFIRMED");
        });
    }

    @Test
    void 첫_메시지가_500자를_초과하면_채팅방을_생성할_수_없다() {
        RestAssured.given()
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON)
                .header(AcceptanceTestHeaders.MEMBER_ID, 1)
                .body(Map.of("categoryId", 1, "content", "가".repeat(501)))
                .when()
                .post("/api/v1/inquiries/rooms")
                .then()
                .statusCode(400);
    }

    @Test
    void 첫_메시지_이미지가_4장을_초과하면_채팅방을_생성할_수_없다() {
        RestAssured.given()
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON)
                .header(AcceptanceTestHeaders.MEMBER_ID, 1)
                .body(Map.of("categoryId", 1, "imageUrls", List.of("1", "2", "3", "4", "5")))
                .when()
                .post("/api/v1/inquiries/rooms")
                .then()
                .statusCode(400);
    }

    @Test
    @ResetsAcceptanceData
    void 채팅방_목록은_최근_메시지가_있는_방부터_조회된다() {
        Long olderRoomId = createRoomAndGetId(AcceptanceTestHeaders.MEMBER_ID, "1");
        Long newerRoomId = createRoomAndGetId(AcceptanceTestHeaders.MEMBER_ID, "1");
        RestAssured.given()
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON)
                .header(AcceptanceTestHeaders.MEMBER_ID, 1)
                .body(Map.of("content", "추가 문의"))
                .when()
                .post("/api/v1/inquiries/rooms/{roomId}/messages", olderRoomId)
                .then()
                .statusCode(200);

        List<Integer> roomIds = RestAssured.given()
                .accept(ContentType.JSON)
                .header(AcceptanceTestHeaders.MEMBER_ID, 1)
                .when()
                .get("/api/v1/inquiries/rooms")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getList("content.id", Integer.class);

        assertSoftly(softly -> softly.assertThat(roomIds)
                .containsExactly(olderRoomId.intValue(), newerRoomId.intValue()));
    }

    @Test
    @ResetsAcceptanceData
    void 회원의_채팅방_목록을_최신순으로_조회한다() {
        createRoom(AcceptanceTestHeaders.MEMBER_ID, "1");
        createRoom(AcceptanceTestHeaders.MEMBER_ID, "1");

        Map<String, Object> result = RestAssured.given()
                .accept(ContentType.JSON)
                .header(AcceptanceTestHeaders.MEMBER_ID, 1)
                .when()
                .get("/api/v1/inquiries/rooms")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getMap("$");

        List<Map<String, Object>> content = content(result);
        assertSoftly(softly -> {
            softly.assertThat(result.get("totalElements")).isEqualTo(2);
            softly.assertThat(result.get("size")).isEqualTo(20);
            softly.assertThat(content).hasSize(2);
        });
    }

    @Test
    @ResetsAcceptanceData
    void 비회원의_채팅방_목록을_guestId로_조회한다() {
        createRoom("X-Guest-Id", "e4560796-3db9-4f26-828a-c356c91d5076");

        Map<String, Object> result = RestAssured.given()
                .accept(ContentType.JSON)
                .header("X-Guest-Id", "e4560796-3db9-4f26-828a-c356c91d5076")
                .when()
                .get("/api/v1/inquiries/rooms")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getMap("$");

        assertSoftly(softly -> {
            softly.assertThat(result.get("totalElements")).isEqualTo(1);
            softly.assertThat(content(result)).hasSize(1);
        });
    }

    @Test
    void 회원도_비회원도_아니면_채팅방_목록을_조회할_수_없다() {
        RestAssured.given()
                .accept(ContentType.JSON)
                .when()
                .get("/api/v1/inquiries/rooms")
                .then()
                .statusCode(400);
    }

    @Test
    @ResetsAcceptanceData
    void 본인의_채팅방을_단건_조회한다() {
        Long roomId = createRoomAndGetId(AcceptanceTestHeaders.MEMBER_ID, "1");

        Map<String, Object> result = RestAssured.given()
                .accept(ContentType.JSON)
                .header(AcceptanceTestHeaders.MEMBER_ID, 1)
                .when()
                .get("/api/v1/inquiries/rooms/{roomId}", roomId)
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getMap("$");

        assertSoftly(softly -> {
            softly.assertThat(result.get("id")).isEqualTo(roomId.intValue());
            softly.assertThat(result.get("categoryId")).isEqualTo(1);
            softly.assertThat(result.get("status")).isEqualTo("UNCONFIRMED");
        });
    }

    @Test
    @ResetsAcceptanceData
    void 타인의_채팅방을_단건_조회할_수_없다() {
        Long roomId = createRoomAndGetId(AcceptanceTestHeaders.MEMBER_ID, "1");

        RestAssured.given()
                .accept(ContentType.JSON)
                .header(AcceptanceTestHeaders.MEMBER_ID, 2)
                .when()
                .get("/api/v1/inquiries/rooms/{roomId}", roomId)
                .then()
                .statusCode(403);
    }

    @Test
    void 존재하지_않는_채팅방을_단건_조회할_수_없다() {
        RestAssured.given()
                .accept(ContentType.JSON)
                .header(AcceptanceTestHeaders.MEMBER_ID, 1)
                .when()
                .get("/api/v1/inquiries/rooms/{roomId}", 999999)
                .then()
                .statusCode(404);
    }

    private static void createRoom(String headerName, String headerValue) {
        createRoomAndGetId(headerName, headerValue);
    }

    private static Long createRoomAndGetId(String headerName, String headerValue) {
        Integer id = RestAssured.given()
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON)
                .header(headerName, headerValue)
                .body(Map.of("categoryId", 1, "content", "문의합니다"))
                .when()
                .post("/api/v1/inquiries/rooms")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getInt("id");
        return id.longValue();
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> content(Map<String, Object> page) {
        return (List<Map<String, Object>>) page.get("content");
    }

    private List<String> uploadImages(int memberId, int count) {
        RequestSpecification request = RestAssured.given()
                .accept(ContentType.JSON)
                .header(AcceptanceTestHeaders.MEMBER_ID, memberId);
        for (int i = 0; i < count; i++) {
            request.multiPart("images", i + ".png", ("image" + i).getBytes(), "image/png");
        }
        return request.when()
                .post("/api/v1/inquiries/images")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getList("imageUrls", String.class);
    }
}
