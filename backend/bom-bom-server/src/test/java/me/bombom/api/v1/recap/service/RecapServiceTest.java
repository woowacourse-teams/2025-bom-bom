package me.bombom.api.v1.recap.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import me.bombom.api.v1.article.repository.ArticleReadHistoryRepository;
import me.bombom.api.v1.bookmark.repository.BookmarkRepository;
import me.bombom.api.v1.common.Language;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.highlight.repository.HighlightRepository;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.dto.CategoryReadCount;
import me.bombom.api.v1.reading.dto.MonthlyReadCount;
import me.bombom.api.v1.recap.domain.RecapPeriod;
import me.bombom.api.v1.recap.dto.response.RecapResponse.Category;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RecapServiceTest {

    private static final RecapPeriod PERIOD = new RecapPeriod(
            LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 26), LocalDateTime.of(2026, 12, 27, 0, 0));

    @Mock
    private Member member;

    @Mock
    private ArticleReadHistoryRepository reads;

    @Mock
    private BookmarkRepository bookmarks;

    @Mock
    private HighlightRepository highlights;

    @Mock
    private RecapChallengeService challenges;

    @InjectMocks
    private RecapService service;

    @Test
    void 가입한_지_한_달이_안_되면_활동_기록을_조회하지_않는다() {
        given(member.getCreatedAt()).willReturn(LocalDateTime.of(2026, 11, 27, 0, 0));

        assertThat(service.checkVisibility(member, PERIOD)).isFalse();
        assertThatThrownBy(() -> service.summarizeRecap(member, PERIOD, Language.KO)).isInstanceOf(CIllegalArgumentException.class);
        verifyNoInteractions(reads, bookmarks, highlights, challenges);
    }

    @Test
    void 아홉_편만_읽으면_보관함과_챌린지를_조회하지_않는다() {
        givenReadCount(9);

        assertThatThrownBy(() -> service.summarizeRecap(member, PERIOD, Language.KO)).isInstanceOf(CIllegalArgumentException.class);
        verifyNoInteractions(bookmarks, highlights, challenges);
    }

    @Test
    void 상위_네_분야를_제외한_글과_미분류_글을_기타로_한번만_합산한다() {
        givenReadCount(25);
        given(reads.countReadsByCategory("ko", 1L, PERIOD.start().atStartOfDay(), PERIOD.endExclusive()))
                .willReturn(List.of(
                        new CategoryReadCount(1L, "경제", "경제", 6),
                        new CategoryReadCount(2L, "기타", "기타", 5),
                        new CategoryReadCount(3L, "사회", "사회", 4),
                        new CategoryReadCount(4L, "문화", "문화", 3),
                        new CategoryReadCount(5L, "IT", "IT", 2),
                        new CategoryReadCount(6L, "여행", "여행", 1)
                ));

        var reading = service.summarizeRecap(member, PERIOD, Language.KO).reading();

        assertThat(reading.categories()).containsExactly(
                new Category(1L, "경제", 6), new Category(3L, "사회", 4),
                new Category(4L, "문화", 3), new Category(5L, "IT", 2),
                new Category(null, "기타", 10)
        );
        assertThat(reading.categories().stream().mapToInt(Category::readCount).sum()).isEqualTo(reading.articleCount());
    }

    private void givenReadCount(int count) {
        given(member.getId()).willReturn(1L);
        given(member.getCreatedAt()).willReturn(LocalDateTime.of(2026, 11, 26, 0, 0));
        given(reads.countMonthlyReads(1L, PERIOD.start().atStartOfDay(), PERIOD.endExclusive()))
                .willReturn(List.of(new MonthlyReadCount(2026, 12, count)));
    }
}
