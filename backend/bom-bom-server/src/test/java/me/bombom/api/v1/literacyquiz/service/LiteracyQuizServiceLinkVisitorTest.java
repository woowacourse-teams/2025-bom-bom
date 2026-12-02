package me.bombom.api.v1.literacyquiz.service;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

import me.bombom.support.integration.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

@IntegrationTest
class LiteracyQuizServiceLinkVisitorTest {

    private static final long NEW_MEMBER_ID = 10L;
    private static final long OTHER_MEMBER_ID = 20L;
    private static final String VISITOR_ID = "visitor-link";

    @Autowired
    private LiteracyQuizService literacyQuizService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        insertAttempt("LINKME01", VISITOR_ID, null);
        insertAttempt("LINKME02", VISITOR_ID, null);
        insertAttempt("OTHERS01", VISITOR_ID, OTHER_MEMBER_ID);
        insertAttempt("ANOTHER1", "visitor-another", null);
        insertAttempt("CLAIMED1", "visitor-claimed", OTHER_MEMBER_ID);
    }

    @Test
    void 방문자의_회원_없는_시도에만_회원을_붙이고_붙인_수를_돌려준다() {
        int linkedCount = literacyQuizService.linkVisitor(NEW_MEMBER_ID, VISITOR_ID);

        assertSoftly(softly -> {
            softly.assertThat(linkedCount).isEqualTo(2);
            softly.assertThat(memberIdOf("LINKME01")).isEqualTo(NEW_MEMBER_ID);
            softly.assertThat(memberIdOf("LINKME02")).isEqualTo(NEW_MEMBER_ID);
            softly.assertThat(memberIdOf("OTHERS01")).isEqualTo(OTHER_MEMBER_ID);
            softly.assertThat(memberIdOf("ANOTHER1")).isNull();
        });
    }

    @Test
    void 방문자_식별값_앞뒤_공백은_무시한다() {
        int linkedCount = literacyQuizService.linkVisitor(NEW_MEMBER_ID, "  " + VISITOR_ID + " ");

        assertSoftly(softly -> {
            softly.assertThat(linkedCount).isEqualTo(2);
            softly.assertThat(memberIdOf("LINKME01")).isEqualTo(NEW_MEMBER_ID);
        });
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void 방문자_식별값이_비면_아무것도_붙이지_않는다(String visitorId) {
        int linkedCount = literacyQuizService.linkVisitor(NEW_MEMBER_ID, visitorId);

        assertSoftly(softly -> {
            softly.assertThat(linkedCount).isZero();
            softly.assertThat(memberIdOf("LINKME01")).isNull();
            softly.assertThat(memberIdOf("ANOTHER1")).isNull();
        });
    }

    @Test
    void 이미_다른_회원이_붙은_시도는_그대로_둔다() {
        int linkedCount = literacyQuizService.linkVisitor(NEW_MEMBER_ID, "visitor-claimed");

        assertSoftly(softly -> {
            softly.assertThat(linkedCount).isZero();
            softly.assertThat(memberIdOf("CLAIMED1")).isEqualTo(OTHER_MEMBER_ID);
        });
    }

    private void insertAttempt(String attemptCode, String visitorId, Long memberId) {
        jdbcTemplate.update("""
                INSERT INTO literacy_quiz_attempt (attempt_code, visitor_id, member_id, platform, ranked, started_at)
                VALUES (?, ?, ?, 'WEB', FALSE, '2026-11-02 09:00:00')
                """, attemptCode, visitorId, memberId);
    }

    private Long memberIdOf(String attemptCode) {
        return jdbcTemplate.queryForObject(
                "SELECT member_id FROM literacy_quiz_attempt WHERE attempt_code = ?", Long.class, attemptCode);
    }
}
