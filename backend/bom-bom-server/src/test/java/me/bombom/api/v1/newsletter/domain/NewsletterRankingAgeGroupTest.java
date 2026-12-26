package me.bombom.api.v1.newsletter.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class NewsletterRankingAgeGroupTest {

    private static final int CURRENT_YEAR = 2026;

    @ParameterizedTest
    @CsvSource({
            "2016, AGE10S",
            "2007, AGE10S",
            "2006, AGE20S",
            "1996, AGE30S",
            "1986, AGE40S",
            "1976, AGE50PLUS",
            "1966, AGE50PLUS",
            "1930, AGE50PLUS"
    })
    void 생년월일을_등록한_회원은_전체와_자기_연령대에서_센다(int birthYear, NewsletterRankingAgeGroup ageGroup) {
        assertThat(NewsletterRankingAgeGroup.of(birthYear, CURRENT_YEAR))
                .isEqualTo(List.of(NewsletterRankingAgeGroup.ALL, ageGroup));
    }

    @ParameterizedTest
    @ValueSource(ints = {2017, 2026})
    void 열_살보다_어리면_전체에서만_센다(int birthYear) {
        assertThat(NewsletterRankingAgeGroup.of(birthYear, CURRENT_YEAR))
                .containsExactly(NewsletterRankingAgeGroup.ALL);
    }

    @Test
    void 생년월일을_등록하지_않았으면_전체에서만_센다() {
        assertThat(NewsletterRankingAgeGroup.of(NewsletterRankingAgeGroup.UNKNOWN_BIRTH_YEAR, CURRENT_YEAR))
                .containsExactly(NewsletterRankingAgeGroup.ALL);
    }
}
