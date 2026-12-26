package me.bombom.api.v1.newsletter.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import me.bombom.api.v1.newsletter.dto.DailyFirstArticle;
import org.junit.jupiter.api.Test;

class ArticleIdBoundariesTest {

    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 21);
    private static final ArticleIdBoundaries BOUNDARIES = new ArticleIdBoundaries(List.of(
            new DailyFirstArticle(MONDAY, 100L),
            new DailyFirstArticle(MONDAY.plusDays(1), 170L),
            new DailyFirstArticle(MONDAY.plusDays(3), 250L)
    ));

    @Test
    void 그날_처음_도착한_글부터_다음에_도착한_날의_첫_글_앞까지다() {
        assertThat(BOUNDARIES.between(MONDAY, MONDAY.plusDays(1))).hasValue(new ArticleIdRange(100L, 170L));
        assertThat(BOUNDARIES.between(MONDAY.plusDays(1), MONDAY.plusDays(2))).hasValue(new ArticleIdRange(170L, 250L));
        assertThat(BOUNDARIES.between(MONDAY, MONDAY.plusDays(3))).hasValue(new ArticleIdRange(100L, 250L));
    }

    @Test
    void 뒤에_도착한_글이_없으면_끝을_두지_않는다() {
        assertThat(BOUNDARIES.between(MONDAY.plusDays(3), MONDAY.plusDays(4)))
                .hasValue(new ArticleIdRange(250L, Long.MAX_VALUE));
    }

    @Test
    void 그사이_도착한_글이_없으면_범위도_없다() {
        assertThat(BOUNDARIES.between(MONDAY.plusDays(2), MONDAY.plusDays(3))).isEmpty();
        assertThat(BOUNDARIES.between(MONDAY.plusDays(4), MONDAY.plusDays(5))).isEmpty();
    }
}
