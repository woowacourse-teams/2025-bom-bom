package me.bombom.api.v1.reading.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import me.bombom.support.acceptance.AcceptanceTest;
import me.bombom.support.acceptance.AcceptanceTestHeaders;
import me.bombom.support.acceptance.AdditionalAcceptanceDataSet;
import me.bombom.support.time.MutableClock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;

@AcceptanceTest("acceptance/reading/ranking.json")
class ReadingRankingControllerTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 28);
    private static final long DIAMOND_MEMBER_ID = 1L;
    private static final long NOT_IN_LEAGUE_MEMBER_ID = 2L;

    @Autowired
    private MutableClock clock;

    @BeforeEach
    void setUp() {
        clock.setDate(TODAY);
    }

    @Test
    void 월간_순위에_어제보다_오르내린_계단과_리그_단계를_함께_준다() {
        JsonPath response = getRanking("month", 5);

        assertSoftly(softly -> {
            softly.assertThat(response.getList("data.nickname"))
                    .containsExactly("오늘졸업", "오래된회원", "새루키", "마지막날루키", "어제가입");
            softly.assertThat(response.getList("data.rankChange")).containsExactly(2, -1, 0, null, null);
            softly.assertThat(response.getList("data.isNew")).containsExactly(false, false, false, true, true);
            softly.assertThat(response.getList("data.leagueTier"))
                    .containsExactly(null, "DIAMOND", null, "SPROUT", null);
        });
    }

    @Test
    void 매월_1일의_월간_순위는_지난달_순위와_견주지_않는다() {
        clock.setDate(LocalDate.of(2027, 1, 1));

        assertThat(getRanking("month", 5).getList("data.isNew")).containsOnly(false);
    }

    @Test
    void 어제_순위가_남아_있지_않으면_변동을_비운다() {
        JsonPath response = getRanking("streak", 3);

        assertSoftly(softly -> {
            softly.assertThat(response.getList("data.nickname")).containsExactly("오래된회원", "오늘졸업", "마지막날루키");
            softly.assertThat(response.getList("data.rankChange")).containsOnlyNulls();
            softly.assertThat(response.getList("data.isNew")).containsOnly(false);
            softly.assertThat(response.getList("data.leagueTier")).containsExactly("DIAMOND", null, "SPROUT");
        });
    }

    @ParameterizedTest
    @CsvSource({"month", "streak"})
    void 내_순위에도_리그_단계를_준다(String ranking) {
        String path = "/api/v1/members/me/reading/" + ranking + "/rank/me";

        assertThat(getAs(DIAMOND_MEMBER_ID, path).getString("leagueTier")).isEqualTo("DIAMOND");
    }

    @Test
    void 리그에_참여하지_않으면_내_순위의_리그_단계가_없다() {
        assertThat(getAs(NOT_IN_LEAGUE_MEMBER_ID, "/api/v1/members/me/reading/month/rank/me").getString("leagueTier"))
                .isNull();
    }

    @Test
    void 루키_순위는_가입_100일째까지의_회원만_가입한_날부터_읽은_수로_매긴다() {
        JsonPath response = getRanking("rookie", 10);

        assertSoftly(softly -> {
            softly.assertThat(response.getList("data.nickname")).containsExactly("마지막날루키", "새루키", "어제가입");
            softly.assertThat(response.getList("data.rank")).containsExactly(1, 1, 3);
            softly.assertThat(response.getList("data.readCount")).containsExactly(15, 15, 5);
            softly.assertThat(response.getList("data.joinedDays")).containsExactly(100, 28, 2);
            softly.assertThat(response.getList("data.rankChange")).containsExactly(0, 1, null);
            softly.assertThat(response.getList("data.isNew")).containsExactly(false, false, true);
            softly.assertThat(response.getList("data.leagueTier")).containsExactly("SPROUT", null, null);
            softly.assertThat(response.getString("data[0].badges.monthlyRanking.grade")).isEqualTo("GOLD");
            softly.assertThat((Object) response.get("data[1].badges")).isNull();
        });
    }

    @Test
    @AdditionalAcceptanceDataSet("acceptance/reading/ranking-duplicate-badge.json")
    void 같은_달_배지가_두_번_발급돼도_루키_순위에_한_번만_나온다() {
        assertThat(getRanking("rookie", 10).getList("data.nickname"))
                .containsExactly("마지막날루키", "새루키", "어제가입");
    }

    @Test
    void 연간_순위는_지난달까지의_연간_기록에_이번_달_읽은_수를_더한다() {
        JsonPath response = getRanking("year", 3);

        assertSoftly(softly -> {
            softly.assertThat(response.getInt("year")).isEqualTo(2026);
            softly.assertThat(response.getString("baseDate")).isEqualTo("2026-12-28");
            softly.assertThat(response.getBoolean("isClosed")).isFalse();
            softly.assertThat(response.getInt("readerCount")).isEqualTo(5);
            softly.assertThat(response.getInt("readCount")).isEqualTo(275);
            softly.assertThat(response.getList("data.nickname")).containsExactly("오늘졸업", "오래된회원", "마지막날루키");
            softly.assertThat(response.getList("data.rank")).containsExactly(1, 1, 3);
            softly.assertThat(response.getList("data.readCount")).containsExactly(120, 120, 15);
            softly.assertThat(response.getList("data.bestMonthlyRank"))
                    .isEqualTo(Arrays.asList(null, Map.of("rank", 1, "months", List.of(9, 11)), null));
            softly.assertThat(response.getList("data.leagueTier")).containsExactly(null, "DIAMOND", "SPROUT");
            softly.assertThat(response.getString("data[1].badges.streak.tier")).isEqualTo("THIRTY");
        });
    }

    @Test
    void 새해_1월에는_이번_달을_더하지_않은_지난해_결과를_준다() {
        clock.setDate(LocalDate.of(2027, 1, 2));

        JsonPath response = getRanking("year", 1);

        assertSoftly(softly -> {
            softly.assertThat(response.getInt("year")).isEqualTo(2026);
            softly.assertThat(response.getString("baseDate")).isEqualTo("2026-12-31");
            softly.assertThat(response.getBoolean("isClosed")).isTrue();
            softly.assertThat(response.getList("data.readCount")).containsExactly(100);
        });
    }

    @ParameterizedTest
    @CsvSource({"rookie, 0", "rookie, 101", "year, 0", "year, 101"})
    void limit이_범위를_벗어나면_400이다(String ranking, int limit) {
        RestAssured.given()
                .queryParam("limit", limit)
                .when()
                .get("/api/v1/members/me/reading/" + ranking + "/rank")
                .then()
                .statusCode(400);
    }

    /**
     * 마지막날루키(회원 3)만 봄이를 저장했다(acceptance/bomi/ranking-bomi.json).
     */
    @ParameterizedTest
    @ValueSource(strings = {"month", "rookie", "year"})
    @AdditionalAcceptanceDataSet("acceptance/bomi/ranking-bomi.json")
    void 순위의_회원마다_봄이를_주고_저장한_적_없는_회원은_기본_모습이다(String ranking) {
        JsonPath response = getRanking(ranking, 10);

        assertSoftly(softly -> {
            softly.assertThat(response.getString("data.find { it.nickname == '마지막날루키' }.bomi.pose")).isEqualTo("STANDING");
            softly.assertThat(response.getInt("data.find { it.nickname == '마지막날루키' }.bomi.items.hair")).isEqualTo(2);
            softly.assertThat(response.getInt("data.find { it.nickname == '마지막날루키' }.bomi.items.face")).isEqualTo(4);
            softly.assertThat(response.getInt("data.find { it.nickname == '마지막날루키' }.bomi.items.neck")).isEqualTo(9);
            softly.assertThat(response.getList("data.findAll { it.nickname != '마지막날루키' }.bomi.pose")).isNotEmpty().containsOnly("STANDING");
            softly.assertThat(response.getList("data.findAll { it.nickname != '마지막날루키' }.bomi.items.hair")).containsOnly(11);
            softly.assertThat(response.getList("data.findAll { it.nickname != '마지막날루키' }.bomi.items.face")).containsOnly(3);
            softly.assertThat(response.getList("data.findAll { it.nickname != '마지막날루키' }.bomi.items.neck")).containsOnlyNulls();
        });
    }

    private static JsonPath getRanking(String ranking, int limit) {
        return RestAssured.given()
                .accept(ContentType.JSON)
                .queryParam("limit", limit)
                .when()
                .get("/api/v1/members/me/reading/" + ranking + "/rank")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract()
                .jsonPath();
    }

    private static JsonPath getAs(long memberId, String path) {
        return RestAssured.given()
                .accept(ContentType.JSON)
                .header(AcceptanceTestHeaders.MEMBER_ID, memberId)
                .when()
                .get(path)
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract()
                .jsonPath();
    }
}
