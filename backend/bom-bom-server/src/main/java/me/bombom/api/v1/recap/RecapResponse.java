package me.bombom.api.v1.recap;

import java.time.LocalDate;
import java.util.List;

public record RecapResponse(Reading reading, Bookmarks bookmarks, List<Highlight> highlights, RecapChallenge challenge) {

    public record Reading(int articleCount, int newsletterCount, List<Monthly> monthly,
                          List<Newsletter> topNewsletters, List<Category> categories) {}

    public record Monthly(String yearMonth, int readCount) {}

    public record Newsletter(long newsletterId, String name, String imageUrl, int readCount) {}

    public record Category(Long categoryId, String name, int readCount) {}

    public record Bookmarks(int count, List<Article> articles) {}

    public record Article(long articleId, String title) {}

    public record Highlight(long articleId, String title, String text, LocalDate highlightedOn) {}
}
