package me.bombom.api.v1.league.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class LeagueTierTest {

    private final LeagueTierAttributeConverter converter = new LeagueTierAttributeConverter();

    @ParameterizedTest
    @ValueSource(strings = {"VIBRANIUM", "AURORA"})
    void 오로라는_옛_이름과_새_이름을_모두_읽는다(String name) {
        assertSoftly(softly -> {
            softly.assertThat(LeagueTier.from(name)).isEqualTo(LeagueTier.AURORA);
            softly.assertThat(LeagueTier.ofNullable(name)).isEqualTo(LeagueTier.AURORA);
            softly.assertThat(converter.convertToEntityAttribute(name)).isEqualTo(LeagueTier.AURORA);
        });
    }

    @Test
    void 오로라는_옛_서버도_읽을_수_있는_이름으로_저장한다() {
        assertThat(converter.convertToDatabaseColumn(LeagueTier.AURORA)).isEqualTo("VIBRANIUM");
    }

    @ParameterizedTest
    @EnumSource(LeagueTier.class)
    void 저장한_단계는_그대로_다시_읽는다(LeagueTier tier) {
        assertThat(converter.convertToEntityAttribute(converter.convertToDatabaseColumn(tier))).isEqualTo(tier);
    }

    @Test
    void 단계가_없으면_없는_대로_저장하고_읽는다() {
        assertSoftly(softly -> {
            softly.assertThat(converter.convertToDatabaseColumn(null)).isNull();
            softly.assertThat(converter.convertToEntityAttribute(null)).isNull();
        });
    }

    @Test
    void 응답에는_웹이_읽는_이름을_쓴다() throws Exception {
        assertThat(new ObjectMapper().writeValueAsString(LeagueTier.AURORA)).isEqualTo("\"VIBRANIUM\"");
    }
}
