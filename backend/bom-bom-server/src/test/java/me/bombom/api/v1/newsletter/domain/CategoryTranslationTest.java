package me.bombom.api.v1.newsletter.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class CategoryTranslationTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\t\n"})
    void 번역이_없거나_공백뿐이면_원래_이름을_사용한다(String translation) {
        assertThat(CategoryTranslation.displayName("경제", translation)).isEqualTo("경제");
    }

    @Test
    void 번역의_앞뒤_공백만_제거한다() {
        assertThat(CategoryTranslation.displayName("경제", "  Personal Finance  ")).isEqualTo("Personal Finance");
    }
}
