package me.bombom.api.v1.league.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.ValidatableResponse;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import me.bombom.support.acceptance.AcceptanceTest;
import me.bombom.support.acceptance.AcceptanceTestHeaders;
import me.bombom.support.acceptance.AdditionalAcceptanceDataSet;
import me.bombom.support.acceptance.ResetsAcceptanceData;
import me.bombom.support.time.MutableClock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

@AcceptanceTest("acceptance/league/league.json")
class LeagueControllerTest {

    private static final Instant WEDNESDAY_10_AM = Instant.parse("2026-12-30T10:00:00+09:00");
    private static final Instant SUNDAY_11_PM = Instant.parse("2027-01-03T23:00:00+09:00");
    private static final long GOLD_MEMBER_ID = 6L;
    private static final long NOT_VISITED_MEMBER_ID = 8L;
    private static final long DIAMOND_MEMBER_ID = 9L;
    private static final long NOT_PARTICIPATING_MEMBER_ID = 10L;

    @Autowired
    private MutableClock clock;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        clock.setInstant(WEDNESDAY_10_AM);
    }

    @Test
    void 이번_주_리그는_로그인하지_않아도_볼_수_있다() {
        JsonPath response = get("/api/v1/leagues");

        assertSoftly(softly -> {
            softly.assertThat(response.getBoolean("opened")).isTrue();
            softly.assertThat(response.getString("startDate")).isEqualTo("2026-12-28");
            softly.assertThat(response.getString("endDate")).isEqualTo("2027-01-03");
            softly.assertThat(response.getInt("daysLeft")).isEqualTo(4);
            softly.assertThat(response.getList("tiers.tier")).containsExactly(
                    "SPROUT", "SILVER", "GOLD", "PLATINUM", "EMERALD", "RUBY", "VIBRANIUM", "DIAMOND"
            );
            softly.assertThat(response.getList("tiers.groupCount")).containsExactly(0, 0, 2, 0, 0, 0, 0, 1);
        });
    }

    @Test
    void 마지막_날인_일요일에는_남은_날이_0이다() {
        clock.setInstant(SUNDAY_11_PM);

        assertThat(get("/api/v1/leagues").getInt("daysLeft")).isZero();
    }

    @Test
    void 조별_순위는_XP_읽은_날_먼저_도달한_순이다() {
        JsonPath response = get("/api/v1/leagues/GOLD/groups/2");

        assertSoftly(softly -> {
            softly.assertThat(response.getInt("promotionCount")).isEqualTo(2);
            softly.assertThat(response.getInt("demotionCount")).isEqualTo(2);
            softly.assertThat(response.getList("members.rank")).containsExactly(1, 2, 3, 4, 5, 6, 7, 8);
            softly.assertThat(response.getList("members.nickname")).containsExactly(
                    "밤의서재", "출근길리더", "봄봄이", "모닝커피", "정보수집가", "활자중독", "한줄요약", "주말정독"
            );
            softly.assertThat(response.getList("members.score")).containsExactly(200, 130, 70, 60, 60, 60, 3, 0);
            softly.assertThat(response.getList("members.petLevel")).containsExactly(2, null, 1, null, null, null, null, null);
        });
    }

    @Test
    void 조원의_대표_배지를_함께_주고_독서왕_배지는_지난달_것만_보인다() {
        JsonPath response = get("/api/v1/leagues/GOLD/groups/2");

        assertSoftly(softly -> {
            softly.assertThat(response.getString("members[2].badges.monthlyRanking.grade")).isEqualTo("GOLD");
            softly.assertThat(response.getInt("members[2].badges.monthlyRanking.month")).isEqualTo(11);
            softly.assertThat(response.getString("members[2].badges.streak.tier")).isEqualTo("HUNDRED");
            softly.assertThat((Object) response.get("members[2].badges.challenge")).isNull();
            softly.assertThat((Object) response.get("members[0].badges")).isNull();
        });
    }

    /**
     * 활자중독(회원 3)만 봄이를 저장했다(acceptance/bomi/ranking-bomi.json).
     */
    @Test
    @AdditionalAcceptanceDataSet("acceptance/bomi/ranking-bomi.json")
    void 조원마다_봄이를_주고_저장한_적_없는_조원은_기본_모습이다() {
        JsonPath response = get("/api/v1/leagues/GOLD/groups/2");

        assertSoftly(softly -> {
            softly.assertThat(response.getString("members.find { it.nickname == '활자중독' }.bomi.pose")).isEqualTo("STANDING");
            softly.assertThat(response.getInt("members.find { it.nickname == '활자중독' }.bomi.items.hair")).isEqualTo(2);
            softly.assertThat(response.getInt("members.find { it.nickname == '활자중독' }.bomi.items.face")).isEqualTo(4);
            softly.assertThat(response.getInt("members.find { it.nickname == '활자중독' }.bomi.items.neck")).isEqualTo(9);
            softly.assertThat(response.getList("members.findAll { it.nickname != '활자중독' }.bomi.pose")).isNotEmpty().containsOnly("STANDING");
            softly.assertThat(response.getList("members.findAll { it.nickname != '활자중독' }.bomi.items.hair")).containsOnly(11);
            softly.assertThat(response.getList("members.findAll { it.nickname != '활자중독' }.bomi.items.face")).containsOnly(3);
            softly.assertThat(response.getList("members.findAll { it.nickname != '활자중독' }.bomi.items.neck")).containsOnlyNulls();
        });
    }

    @ParameterizedTest
    @ResetsAcceptanceData
    @ValueSource(strings = {"VIBRANIUM", "AURORA"})
    void 오로라는_DB에_어느_이름으로_있어도_웹이_쓰는_이름으로_답한다(String storedTier) {
        jdbcTemplate.update("UPDATE league_group SET tier = ? WHERE tier = 'DIAMOND'", storedTier);
        jdbcTemplate.update("UPDATE member_league SET tier = ? WHERE tier = 'DIAMOND'", storedTier);

        assertSoftly(softly -> {
            softly.assertThat(get("/api/v1/leagues").getList("tiers.groupCount"))
                    .containsExactly(0, 0, 2, 0, 0, 0, 1, 0);
            softly.assertThat(get("/api/v1/leagues/VIBRANIUM/groups/1").getString("tier")).isEqualTo("VIBRANIUM");
            softly.assertThat(get("/api/v1/leagues/AURORA/groups/1").getString("tier")).isEqualTo("VIBRANIUM");
            softly.assertThat(getAs(DIAMOND_MEMBER_ID, "/api/v1/leagues/me").getString("record.tier"))
                    .isEqualTo("VIBRANIUM");
        });
    }

    @Test
    void 이번_주에_없는_조는_404다() {
        requestTo("/api/v1/leagues/GOLD/groups/3").statusCode(404);
        requestTo("/api/v1/leagues/RUBY/groups/1").statusCode(404);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/v1/leagues/BRONZE/groups/1", "/api/v1/leagues/GOLD/groups/0"})
    void 잘못된_단계나_조_번호는_400이다(String path) {
        requestTo(path).statusCode(400);
    }

    @Test
    void 이번_주_내_기록과_확인하지_않은_지난주_결과를_조회한다() {
        JsonPath response = getAs(GOLD_MEMBER_ID, "/api/v1/leagues/me");

        assertSoftly(softly -> {
            softly.assertThat(response.getString("record.tier")).isEqualTo("GOLD");
            softly.assertThat(response.getInt("record.groupNo")).isEqualTo(2);
            softly.assertThat(response.getInt("record.rank")).isEqualTo(3);
            softly.assertThat(response.getInt("record.score")).isEqualTo(70);
            softly.assertThat(response.getInt("record.xpToPromotion")).isEqualTo(61);
            softly.assertThat(response.getList("record.readDays")).containsExactly("MONDAY", "TUESDAY");
            softly.assertThat(response.getInt("record.keepWeeks")).isEqualTo(3);
            softly.assertThat(response.getInt("record.keepBonus")).isEqualTo(30);
            softly.assertThat(response.getMap("lastResult")).containsExactlyInAnyOrderEntriesOf(Map.of(
                    "result", "PROMOTED",
                    "tier", "SILVER",
                    "nextTier", "GOLD",
                    "groupNo", 3,
                    "groupCount", 2,
                    "rank", 2,
                    "score", 420
            ));
        });
    }

    @Test
    void 다이아몬드는_더_올라갈_단계가_없어_승급까지_XP가_없다() {
        JsonPath response = getAs(DIAMOND_MEMBER_ID, "/api/v1/leagues/me");

        assertSoftly(softly -> {
            softly.assertThat(response.getString("record.tier")).isEqualTo("DIAMOND");
            softly.assertThat((Object) response.get("record.xpToPromotion")).isNull();
            softly.assertThat((Object) response.get("lastResult")).isNull();
        });
    }

    @Test
    void 아직_읽지_않아_참여_전이면_내_기록이_없다() {
        JsonPath response = getAs(NOT_PARTICIPATING_MEMBER_ID, "/api/v1/leagues/me");

        assertSoftly(softly -> {
            softly.assertThat((Object) response.get("record")).isNull();
            softly.assertThat((Object) response.get("lastResult")).isNull();
        });
    }

    @Test
    @ResetsAcceptanceData
    void 지난주_결과를_확인하면_다시_보이지_않는다() {
        checkLastResult(GOLD_MEMBER_ID).statusCode(204);
        checkLastResult(GOLD_MEMBER_ID).statusCode(204);

        JsonPath response = getAs(GOLD_MEMBER_ID, "/api/v1/leagues/me");

        assertSoftly(softly -> {
            softly.assertThat((Object) response.get("lastResult")).isNull();
            softly.assertThat((Object) response.get("record")).isNotNull();
        });
    }

    @Test
    void 지난주_결과가_없어도_확인은_성공한다() {
        checkLastResult(NOT_PARTICIPATING_MEMBER_ID).statusCode(204);
        checkLastResult(DIAMOND_MEMBER_ID).statusCode(204);
    }

    @Test
    void 로그인하지_않으면_나의_리그를_볼_수_없다() {
        requestTo("/api/v1/leagues/me").statusCode(401);
        RestAssured.given()
                .when()
                .post("/api/v1/leagues/me/last-result/check")
                .then()
                .statusCode(401);
    }

    @Test
    @ResetsAcceptanceData
    void 그날_첫_요청에만_접속_XP를_받고_첫_응답에_바로_보인다() {
        int firstScore = getAs(NOT_VISITED_MEMBER_ID, "/api/v1/leagues/me").getInt("record.score");
        int secondScore = getAs(NOT_VISITED_MEMBER_ID, "/api/v1/leagues/me").getInt("record.score");
        clock.setInstant(SUNDAY_11_PM);
        int sundayScore = getAs(NOT_VISITED_MEMBER_ID, "/api/v1/leagues/me").getInt("record.score");

        assertSoftly(softly -> {
            softly.assertThat(List.of(firstScore, secondScore, sundayScore)).containsExactly(3, 3, 6);
            softly.assertThat(queryVisitMask(NOT_VISITED_MEMBER_ID)).isEqualTo(4 + 64);
        });
    }

    private int queryVisitMask(long memberId) {
        return jdbcTemplate.queryForObject(
                "SELECT visit_mask FROM league_member WHERE week_id = 2 AND member_id = ?",
                Integer.class,
                memberId
        );
    }

    private static JsonPath get(String path) {
        return requestTo(path)
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract()
                .jsonPath();
    }

    private static ValidatableResponse requestTo(String path) {
        return RestAssured.given()
                .accept(ContentType.JSON)
                .when()
                .get(path)
                .then();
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

    private static ValidatableResponse checkLastResult(long memberId) {
        return RestAssured.given()
                .header(AcceptanceTestHeaders.MEMBER_ID, memberId)
                .when()
                .post("/api/v1/leagues/me/last-result/check")
                .then();
    }
}
