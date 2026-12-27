package me.bombom.api.v1.recap.service;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.bombom.api.v1.article.repository.ArticleReadHistoryRepository;
import me.bombom.api.v1.bookmark.repository.BookmarkRepository;
import me.bombom.api.v1.common.Language;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorDetail;
import me.bombom.api.v1.highlight.repository.HighlightRepository;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.dto.CategoryReadCount;
import me.bombom.api.v1.reading.dto.MonthlyReadCount;
import me.bombom.api.v1.recap.domain.RecapPeriod;
import me.bombom.api.v1.recap.dto.response.RecapResponse;
import me.bombom.api.v1.recap.dto.response.RecapResponse.Article;
import me.bombom.api.v1.recap.dto.response.RecapResponse.Bookmarks;
import me.bombom.api.v1.recap.dto.response.RecapResponse.Category;
import me.bombom.api.v1.recap.dto.response.RecapResponse.Highlight;
import me.bombom.api.v1.recap.dto.response.RecapResponse.Monthly;
import me.bombom.api.v1.recap.dto.response.RecapResponse.Newsletter;
import me.bombom.api.v1.recap.dto.response.RecapResponse.Reading;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecapService {

    private static final int MINIMUM_READS = 10;
    private static final int TOP_CATEGORY_LIMIT = 4;
    private static final String OTHER_CATEGORY = "기타";

    private final ArticleReadHistoryRepository readHistoryRepository;
    private final BookmarkRepository bookmarkRepository;
    private final HighlightRepository highlightRepository;
    private final RecapChallengeService challenges;

    public boolean checkVisibility(Member member, RecapPeriod period) {
        return eligible(member, period) && readHistoryRepository.findReadMarkerAtOffset(
                member.getId(), period.start().atStartOfDay(), period.endExclusive(), MINIMUM_READS - 1
        ).isPresent();
    }

    private boolean eligible(Member member, RecapPeriod period) {
        if (member.getCreatedAt() == null) {
            log.warn("가입일 누락 memberId={}", member.getId());
        }
        return period.eligibleSince(member.getCreatedAt());
    }

    public RecapResponse summarizeRecap(Member member, RecapPeriod period, Language language) {
        if (!eligible(member, period)) {
            throw new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND);
        }
        long id = member.getId();
        LocalDateTime start = period.start().atStartOfDay();
        LocalDateTime end = period.endExclusive();
        var counts = readHistoryRepository.countMonthlyReads(id, start, end);
        int total = Math.toIntExact(counts.stream().mapToLong(MonthlyReadCount::count).sum());
        if (total < MINIMUM_READS) {
            throw new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND);
        }

        var newsletters = readHistoryRepository.findFrequentReadNewsletters(
                id, start, end, total, true, language.code()
        );
        String missingName = language == Language.EN ? "Newsletter" : "뉴스레터";
        var top = newsletters.stream().limit(3)
                .map(n -> new Newsletter(n.newsletterId(), n.name() == null ? missingName : n.name(),
                        n.imageUrl(), Math.toIntExact(n.readCount())))
                .toList();
        var categories = categories(
                readHistoryRepository.countReadsByCategory(language.code(), id, start, end), total, language
        );
        var reading = new Reading(total, newsletters.size(), fillMonths(counts, period), top, categories);
        return new RecapResponse(reading, bookmarks(id, start, end), highlights(id, start, end),
                challenges.summarizeChallenges(id, period));
    }

    private Bookmarks bookmarks(long id, LocalDateTime start, LocalDateTime end) {
        var rows = bookmarkRepository.findRecentBookmarksWithCount(id, start, end, 3);
        int count = rows.isEmpty() ? 0 : Math.toIntExact(rows.getFirst().total());
        return new Bookmarks(count, rows.stream().map(row -> new Article(row.articleId(), row.title())).toList());
    }

    private List<Highlight> highlights(long id, LocalDateTime start, LocalDateTime end) {
        return highlightRepository.findLatestHighlightsPerArticle(id, start, end, 2).reversed().stream()
                .map(Highlight::from)
                .toList();
    }

    private List<Monthly> fillMonths(List<MonthlyReadCount> rows, RecapPeriod period) {
        var counts = rows.stream().collect(Collectors.toMap(
                row -> YearMonth.of(row.year(), row.month()), row -> Math.toIntExact(row.count())));
        List<Monthly> months = new ArrayList<>();
        YearMonth end = YearMonth.from(period.end());
        for (YearMonth month = YearMonth.from(period.start()); !month.isAfter(end); month = month.plusMonths(1)) {
            months.add(new Monthly(month.toString(), counts.getOrDefault(month, 0)));
        }
        return months;
    }

    private List<Category> categories(List<CategoryReadCount> rows, int total, Language language) {
        List<Category> categories = new ArrayList<>();
        // 원래 기타로 분류된 글과 분류가 삭제된 글, 상위 네 분야 밖의 글을 합산한다.
        int other = total;
        for (CategoryReadCount row : rows) {
            if (categories.size() == TOP_CATEGORY_LIMIT) {
                break;
            }
            if (!OTHER_CATEGORY.equals(row.originalName())) {
                int count = Math.toIntExact(row.count());
                categories.add(new Category(row.id(), row.name(), count));
                other -= count;
            }
        }
        if (other > 0) {
            categories.add(new Category(null, language == Language.EN ? "Other" : OTHER_CATEGORY, other));
        }
        return categories;
    }
}
