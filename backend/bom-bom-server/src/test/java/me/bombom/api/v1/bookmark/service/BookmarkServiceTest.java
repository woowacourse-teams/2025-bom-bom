package me.bombom.api.v1.bookmark.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import me.bombom.api.v1.TestFixture;
import me.bombom.api.v1.article.domain.Article;
import me.bombom.api.v1.article.repository.ArticleRepository;
import me.bombom.api.v1.bookmark.dto.response.BookmarkCountPerNewsletterResponse;
import me.bombom.api.v1.bookmark.dto.response.BookmarkNewsletterStatisticsResponse;
import me.bombom.api.v1.bookmark.repository.BookmarkRepository;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.repository.MemberRepository;
import me.bombom.api.v1.newsletter.domain.Category;
import me.bombom.api.v1.newsletter.domain.Newsletter;
import me.bombom.api.v1.newsletter.domain.NewsletterDetail;
import me.bombom.api.v1.newsletter.repository.CategoryRepository;
import me.bombom.api.v1.newsletter.repository.NewsletterDetailRepository;
import me.bombom.api.v1.newsletter.repository.NewsletterRepository;
import me.bombom.support.integration.IntegrationTest;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@IntegrationTest
class BookmarkServiceTest {

    @Autowired
    private BookmarkService bookmarkService;

    @Autowired
    private BookmarkRepository bookmarkRepository;

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private NewsletterRepository newsletterRepository;

    @Autowired
    private NewsletterDetailRepository newsletterDetailRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    private Member member;
    private Member otherMember;
    private List<Newsletter> newsletters;
    private List<Article> articles;

    @BeforeEach
    void setUp() {
        member = memberRepository.save(TestFixture.createUniqueMember("bookmarkMember", "bookmarkProvider"));
        otherMember = memberRepository.save(TestFixture.createUniqueMember("otherMember", "otherProvider"));
        List<Category> categories = TestFixture.createCategories();
        categoryRepository.saveAll(categories);
        List<NewsletterDetail> newsletterDetails = TestFixture.createNewsletterDetails();
        newsletterDetailRepository.saveAll(newsletterDetails);
        newsletters = TestFixture.createNewslettersWithDetails(categories, newsletterDetails);
        newsletterRepository.saveAll(newsletters);
        articles = TestFixture.createArticles(member, newsletters);
        articleRepository.saveAll(articles);
    }

    @Test
    void 뉴스레터별_북마크_통계는_북마크가_있는_뉴스레터만_뉴스레터_id_순으로_센다() {
        // given
        // articles: 0=뉴스레터0, 1=뉴스레터1, 2·3=뉴스레터2, 4~10=뉴스레터3
        bookmark(member, articles.get(10));
        bookmark(member, articles.get(4));
        bookmark(member, articles.get(5));
        bookmark(member, articles.get(0));
        bookmark(member, articles.get(2));
        bookmark(member, articles.get(3));
        Article otherMemberArticle = articleRepository.save(TestFixture.createArticle(
                "다른 회원 글",
                otherMember.getId(),
                newsletters.get(1).getId(),
                articles.get(1).getArrivedDateTime()
        ));
        bookmark(otherMember, otherMemberArticle);

        // when
        BookmarkNewsletterStatisticsResponse result = bookmarkService.getBookmarkNewsletterStatistics(member);

        // then
        assertSoftly(softly -> {
            softly.assertThat(result.totalCount()).isEqualTo(6);
            softly.assertThat(result.newsletters()).containsExactly(
                    BookmarkCountPerNewsletterResponse.of(newsletters.get(0), 1),
                    BookmarkCountPerNewsletterResponse.of(newsletters.get(2), 2),
                    BookmarkCountPerNewsletterResponse.of(newsletters.get(3), 3)
            );
        });
    }

    @Test
    void 북마크가_없으면_빈_통계를_돌려준다() {
        // when
        BookmarkNewsletterStatisticsResponse result = bookmarkService.getBookmarkNewsletterStatistics(member);

        // then
        assertSoftly(softly -> {
            softly.assertThat(result.totalCount()).isZero();
            softly.assertThat(result.newsletters()).isEmpty();
        });
    }

    @Test
    void 뉴스레터별_북마크_통계는_뉴스레터_수와_관계없이_쿼리를_한_번만_보낸다() {
        // given
        bookmark(member, articles.get(0));
        bookmark(member, articles.get(1));
        bookmark(member, articles.get(2));
        bookmark(member, articles.get(4));
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        boolean statisticsEnabledBefore = statistics.isStatisticsEnabled();
        statistics.setStatisticsEnabled(true);
        statistics.clear();

        // when
        long prepareStatementCount;
        try {
            bookmarkService.getBookmarkNewsletterStatistics(member);
            prepareStatementCount = statistics.getPrepareStatementCount();
        } finally {
            statistics.setStatisticsEnabled(statisticsEnabledBefore);
        }

        // then
        assertThat(prepareStatementCount).isEqualTo(1);
    }

    private void bookmark(Member bookmarkOwner, Article article) {
        bookmarkRepository.save(TestFixture.createBookmark(bookmarkOwner, article.getId()));
    }
}
