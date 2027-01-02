package me.bombom.api.v1.article.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import me.bombom.api.v1.TestFixture;
import me.bombom.api.v1.article.domain.Article;
import me.bombom.api.v1.article.domain.ArticleReadHistory;
import me.bombom.api.v1.article.dto.request.ArticleSearchOptionsRequest;
import me.bombom.api.v1.article.dto.request.ArticlesOptionsRequest;
import me.bombom.api.v1.article.dto.request.DeleteArticlesRequest;
import me.bombom.api.v1.article.dto.response.ArticleCountPerNewsletterResponse;
import me.bombom.api.v1.article.dto.response.ArticleDetailResponse;
import me.bombom.api.v1.article.dto.response.ArticleNewsletterStatisticsResponse;
import me.bombom.api.v1.article.dto.response.ArticleResponse;
import me.bombom.api.v1.article.dto.response.MarkAsReadResponse;
import me.bombom.api.v1.article.event.MarkAsReadEvent;
import me.bombom.api.v1.article.repository.ArticleReadHistoryRepository;
import me.bombom.api.v1.article.repository.ArticleRepository;
import me.bombom.api.v1.bookmark.domain.Bookmark;
import me.bombom.api.v1.bookmark.repository.BookmarkRepository;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorDetail;
import me.bombom.api.v1.common.exception.UnauthorizedException;
import me.bombom.api.v1.highlight.domain.Color;
import me.bombom.api.v1.highlight.domain.Highlight;
import me.bombom.api.v1.highlight.domain.HighlightLocation;
import me.bombom.api.v1.highlight.repository.HighlightRepository;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.domain.Role;
import me.bombom.api.v1.member.repository.MemberRepository;
import me.bombom.api.v1.member.repository.RoleRepository;
import me.bombom.api.v1.newsletter.domain.Category;
import me.bombom.api.v1.newsletter.domain.Newsletter;
import me.bombom.api.v1.newsletter.domain.NewsletterDetail;
import me.bombom.api.v1.newsletter.repository.CategoryRepository;
import me.bombom.api.v1.newsletter.repository.NewsletterDetailRepository;
import me.bombom.api.v1.newsletter.repository.NewsletterRepository;
import me.bombom.api.v1.reading.repository.MemberReadTokenBucketRepository;
import me.bombom.support.integration.IntegrationTest;
import me.bombom.support.time.MutableClock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;

@IntegrationTest
@RecordApplicationEvents
class ArticleServiceTest {

    private static final LocalDateTime BASE_TIME = LocalDateTime.of(2025, 7, 15, 10, 0);
    private static final LocalDateTime OLD_ARTICLE_TIME = LocalDateTime.of(2000, 1, 1, 10, 0);
    private static final LocalDateTime RECENT_TIME = LocalDateTime.of(2099, 1, 1, 10, 0);
    private static final LocalDate READ_DATE = LocalDate.of(2026, 1, 1);
    private static final LocalDateTime READ_AT = READ_DATE.atStartOfDay();

    @Autowired
    private ArticleService articleService;

    @Autowired
    private NewsletterRepository newsletterRepository;

    @Autowired
    private NewsletterDetailRepository newsletterDetailRepository;

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private ArticleReadHistoryRepository articleReadHistoryRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private BookmarkRepository bookmarkRepository;

    @Autowired
    private HighlightRepository highlightRepository;

    @Autowired
    private MemberReadTokenBucketRepository memberReadTokenBucketRepository;

    @Autowired
    private ApplicationEvents applicationEvents;

    @Autowired
    private MutableClock clock;

    List<Category> categories;
    List<Newsletter> newsletters;
    List<Article> articles;
    Member member;
    private Long userRoleId;
    private Long adminRoleId;

    @BeforeEach
    public void setup() {
        clock.setDate(READ_DATE);
        ensureRoles();

        member = memberRepository.save(TestFixture.createMemberWithRole("nickname", "providerId", userRoleId));
        categories = TestFixture.createCategories();
        categoryRepository.saveAll(categories);
        List<NewsletterDetail> newsletterDetails = TestFixture.createNewsletterDetails();
        newsletterDetailRepository.saveAll(newsletterDetails);
        newsletters = TestFixture.createNewslettersWithDetails(categories, newsletterDetails);
        newsletterRepository.saveAll(newsletters);
        articles = TestFixture.createArticles(member, newsletters);
        articleRepository.saveAll(articles);
    }

    private void ensureRoles() {
        userRoleId = roleRepository.findByAuthority("USER")
                .map(Role::getId)
                .orElseGet(() -> roleRepository.save(Role.builder().authority("USER").build()).getId());
        adminRoleId = roleRepository.findByAuthority("ADMIN")
                .map(Role::getId)
                .orElseGet(() -> roleRepository.save(Role.builder().authority("ADMIN").build()).getId());
    }

    @Test
    void 검색은_도착_시각과_관계없이_article_테이블만_조회한다() {
        // given
        Newsletter targetNewsletter = newsletters.getFirst();
        List<Article> targetArticles = List.of(
                TestFixture.createArticle(
                        "단일 테이블 검색 과거",
                        member.getId(),
                        targetNewsletter.getId(),
                        OLD_ARTICLE_TIME
                ),
                TestFixture.createArticle(
                        "단일 테이블 검색 최근",
                        member.getId(),
                        targetNewsletter.getId(),
                        RECENT_TIME
                )
        );
        articleRepository.saveAll(targetArticles);

        // when
        Page<ArticleResponse> result = articleService.getArticlesBySearch(
                member,
                ArticleSearchOptionsRequest.of(targetNewsletter.getId(), "단일 테이블 검색"),
                PageRequest.of(0, 1)
        );

        // then
        assertSoftly(softly -> {
            softly.assertThat(result.getTotalElements()).isEqualTo(2);
            softly.assertThat(result.getContent()).hasSize(1);
            softly.assertThat(result.getContent().getFirst().articleId())
                    .isIn(targetArticles.get(0).getId(), targetArticles.get(1).getId());
        });
    }

    @Test
    void 검색은_article_본문의_부분_문자열을_조회한다() {
        // given
        Newsletter targetNewsletter = newsletters.getFirst();
        Article bodyMatchedArticle = articleRepository.save(Article.builder()
                .title("본문 검색 테스트")
                .contents("<p>서버 성능을 분석합니다.</p>")
                .contentsText("서버 성능을 분석합니다.")
                .thumbnailUrl("https://example.com/images/thumb.png")
                .expectedReadTime(5)
                .contentsSummary("요약")
                .isRead(false)
                .memberId(member.getId())
                .newsletterId(targetNewsletter.getId())
                .arrivedDateTime(RECENT_TIME)
                .build());

        // when
        Page<ArticleResponse> result = articleService.getArticlesBySearch(
                member,
                ArticleSearchOptionsRequest.of(targetNewsletter.getId(), "서버 성능"),
                PageRequest.of(0, 10)
        );

        // then
        assertSoftly(softly -> {
            softly.assertThat(result.getTotalElements()).isEqualTo(1);
            softly.assertThat(result.getContent())
                    .extracting(ArticleResponse::articleId)
                    .containsExactly(bodyMatchedArticle.getId());
        });
    }

    @Test
    void 검색어의_LIKE_특수문자는_리터럴로_조회한다() {
        // given
        Newsletter literalNewsletter = newsletters.get(0);
        Newsletter wildcardNewsletter = newsletters.get(1);
        Article literalArticle = articleRepository.save(TestFixture.createArticle(
                "성장률 100%_완료\\보고",
                member.getId(),
                literalNewsletter.getId(),
                RECENT_TIME
        ));
        articleRepository.save(TestFixture.createArticle(
                "성장률 1000X완료보고",
                member.getId(),
                wildcardNewsletter.getId(),
                RECENT_TIME
        ));

        // when
        Page<ArticleResponse> result = articleService.getArticlesBySearch(
                member,
                ArticleSearchOptionsRequest.of(null, "100%_완료\\보고"),
                PageRequest.of(0, 10)
        );

        // then
        assertSoftly(softly -> {
            softly.assertThat(result.getTotalElements()).isEqualTo(1);
            softly.assertThat(result.getContent())
                    .extracting(ArticleResponse::articleId)
                    .containsExactly(literalArticle.getId());
        });
    }

    @Test
    void 키워드_통계는_도착_시각과_관계없이_article_테이블만_집계한다() {
        // given
        Newsletter targetNewsletter = newsletters.getFirst();
        articleRepository.saveAll(List.of(
                TestFixture.createArticle(
                        "단일 통계 과거",
                        member.getId(),
                        targetNewsletter.getId(),
                        OLD_ARTICLE_TIME
                ),
                TestFixture.createArticle(
                        "단일 통계 최근",
                        member.getId(),
                        targetNewsletter.getId(),
                        RECENT_TIME
                )
        ));

        // when
        ArticleNewsletterStatisticsResponse result = articleService.getArticleNewsletterStatistics(
                member,
                "단일 통계"
        );

        // then
        assertSoftly(softly -> {
            softly.assertThat(result.totalCount()).isEqualTo(2);
            softly.assertThat(result.newsletters())
                    .filteredOn(statistic -> statistic.id().equals(targetNewsletter.getId()))
                    .extracting(ArticleCountPerNewsletterResponse::articleCount)
                    .containsExactly(2);
        });
    }

    @Test
    void 키워드_통계는_아티클_개수_내림차순으로_정렬한다() {
        // given
        Newsletter firstNewsletter = newsletters.get(1);
        Newsletter secondNewsletter = newsletters.get(0);
        articleRepository.saveAll(List.of(
                TestFixture.createArticle(
                        "통계정렬 세 번째",
                        member.getId(),
                        secondNewsletter.getId(),
                        BASE_TIME
                ),
                TestFixture.createArticle(
                        "통계정렬 첫 번째",
                        member.getId(),
                        firstNewsletter.getId(),
                        BASE_TIME
                ),
                TestFixture.createArticle(
                        "통계정렬 두 번째",
                        member.getId(),
                        firstNewsletter.getId(),
                        BASE_TIME
                )
        ));

        // when
        ArticleNewsletterStatisticsResponse result = articleService.getArticleNewsletterStatistics(
                member,
                "통계정렬"
        );

        // then
        assertSoftly(softly -> {
            softly.assertThat(result.newsletters())
                    .extracting(ArticleCountPerNewsletterResponse::name)
                    .containsExactly(firstNewsletter.getName(), secondNewsletter.getName());
            softly.assertThat(result.newsletters())
                    .extracting(ArticleCountPerNewsletterResponse::articleCount)
                    .containsExactly(2, 1);
        });
    }

    @Test
    void 키워드_통계의_LIKE_특수문자는_리터럴로_집계한다() {
        // given
        Newsletter literalNewsletter = newsletters.get(0);
        Newsletter wildcardNewsletter = newsletters.get(1);
        articleRepository.saveAll(List.of(
                TestFixture.createArticle(
                        "성장률 100%_완료\\보고",
                        member.getId(),
                        literalNewsletter.getId(),
                        BASE_TIME
                ),
                TestFixture.createArticle(
                        "성장률 1000X완료보고",
                        member.getId(),
                        wildcardNewsletter.getId(),
                        BASE_TIME
                )
        ));

        // when
        ArticleNewsletterStatisticsResponse result = articleService.getArticleNewsletterStatistics(
                member,
                "100%_완료\\보고"
        );

        // then
        assertSoftly(softly -> {
            softly.assertThat(result.totalCount()).isEqualTo(1);
            softly.assertThat(result.newsletters())
                    .extracting(ArticleCountPerNewsletterResponse::id)
                    .containsExactly(literalNewsletter.getId());
        });
    }

    @Test
    void 아티클_목록_조회_DESC_정렬_테스트() {
        // given
        Pageable pageable = PageRequest.of(0, 10); // 충분한 크기로 전체 조회

        // when
        Page<ArticleResponse> result = articleService.getArticles(
                member,
                ArticlesOptionsRequest.of(null, null),
                pageable
        );

        // then
        List<ArticleResponse> content = result.getContent();
        assertSoftly(softly -> {
            softly.assertThat(content.get(0).arrivedDateTime()).isAfter(content.get(1).arrivedDateTime());
            softly.assertThat(content.get(1).arrivedDateTime()).isAfter(content.get(2).arrivedDateTime());
        });
    }

    @Test
    void 아티클_목록_조회_뉴스레터_필터링_테스트() {
        // given
        Pageable pageable = PageRequest.of(0, 10);
        Newsletter newsletter = newsletters.getFirst();
        Long newsletterId = newsletter.getId();

        // when
        Page<ArticleResponse> result = articleService.getArticles(
                member,
                ArticlesOptionsRequest.of(null, newsletterId),
                pageable
        );

        // then
        assertSoftly(softly -> {
            softly.assertThat(result.getTotalElements()).isEqualTo(1);
            softly.assertThat(result.getContent()).hasSize(1);
            softly.assertThat(result.getContent()).extracting("newsletter")
                    .extracting("name")
                    .containsExactly(newsletter.getName());
        });
    }

    @Test
    void 아티클_목록_조회_읽지_않은_아티클만_조회한다() {
        // given
        Article readArticle = articles.getFirst();
        readArticle.markAsRead();
        articleRepository.saveAndFlush(readArticle);

        Pageable pageable = PageRequest.of(0, 20);

        // when
        Page<ArticleResponse> result = articleService.getArticles(
                member,
                ArticlesOptionsRequest.of(null, null, true),
                pageable
        );

        // then
        assertSoftly(softly -> {
            softly.assertThat(result.getTotalElements()).isEqualTo(10);
            softly.assertThat(result.getContent()).hasSize(10);
            softly.assertThat(result.getContent())
                    .extracting(ArticleResponse::isRead)
                    .containsOnly(false);
        });
    }

//
//    @Test
//    void 아티클_목록_조회_제목_검색_테스트() {
//        // given
//        Pageable pageable = PageRequest.of(0, 10);
//
//        // when
//        Page<ArticleResponse> result = articleService.getArticles(
//                member,
//                ArticlesOptionsRequest.of(BASE_TIME.toLocalDate(), null, "뉴스"),
//                pageable
//        );
//
//        // then
//        assertSoftly(softly -> {
//            softly.assertThat(result.getContent())
//                    .extracting(ArticleResponse::title)
//                    .allMatch(title -> title.contains("뉴스"));
//            softly.assertThat(result.getContent()).hasSize(2);
//        });
//    }

    @Test
    void 아티클_목록_조회_뉴스레터가_존재하지_않으면_예외() {
        // given
        Pageable pageable = PageRequest.of(0, 10);

        // when & then
        assertThatThrownBy(() -> articleService.getArticles(
                member,
                ArticlesOptionsRequest.of(null, 0L),
                pageable
        )).isInstanceOf(CIllegalArgumentException.class)
                .hasFieldOrPropertyWithValue("errorDetail", ErrorDetail.ENTITY_NOT_FOUND);
    }

    @Test
    void 아티클_목록_조회_페이징_첫번째_페이지_테스트() {
        // given
        Pageable firstPage = PageRequest.of(0, 2);

        // when
        Page<ArticleResponse> result = articleService.getArticles(
                member,
                ArticlesOptionsRequest.of(null, null),
                firstPage
        );

        // then
        assertSoftly(softly -> {
            softly.assertThat(result.getTotalElements()).isEqualTo(11);
            softly.assertThat(result.getTotalPages()).isEqualTo(6);
            softly.assertThat(result.getContent()).hasSize(2);
            softly.assertThat(result.getNumber()).isEqualTo(0);
            softly.assertThat(result.getSize()).isEqualTo(2);
            softly.assertThat(result.isFirst()).isTrue();
            softly.assertThat(result.isLast()).isFalse();
            softly.assertThat(result.hasNext()).isTrue();
            softly.assertThat(result.hasPrevious()).isFalse();
        });
    }

    @Test
    void 아티클_목록_조회_페이징_두번째_페이지_테스트() {
        // given
        Pageable secondPage = PageRequest.of(1, 2);

        // when
        Page<ArticleResponse> result = articleService.getArticles(
                member,
                ArticlesOptionsRequest.of(null, null),
                secondPage
        );

        // then
        assertSoftly(softly -> {
            softly.assertThat(result.getTotalElements()).isEqualTo(11);
            softly.assertThat(result.getTotalPages()).isEqualTo(6);
            softly.assertThat(result.getContent()).hasSize(2);
            softly.assertThat(result.getNumber()).isEqualTo(1);
            softly.assertThat(result.getSize()).isEqualTo(2);
            softly.assertThat(result.isFirst()).isFalse();
            softly.assertThat(result.isLast()).isFalse();
            softly.assertThat(result.hasNext()).isTrue();
            softly.assertThat(result.hasPrevious()).isTrue();
        });
    }

    @Test
    void 아티클_목록_조회_페이징_DESC_정렬_테스트() {
        // given
        Pageable pageable = PageRequest.of(0, 2);

        // when
        Page<ArticleResponse> result = articleService.getArticles(
                member,
                ArticlesOptionsRequest.of(null, null),
                pageable
        );

        // then
        assertSoftly(softly -> {
            softly.assertThat(result.getTotalElements()).isEqualTo(11);
            softly.assertThat(result.getContent()).hasSize(2);
            softly.assertThat(result.getTotalPages()).isEqualTo(6);
            softly.assertThat(result.getContent().get(0).arrivedDateTime())
                    .isAfter(result.getContent().get(1).arrivedDateTime());
        });
    }

    @Test
    void 아티클_목록_조회_북마크_여부_표시_테스트() {
        // given
        // 내 북마크 생성
        bookmarkRepository.save(
                Bookmark.builder()
                        .articleId(articles.getFirst().getId())
                        .memberId(member.getId())
                        .build()
        );

        Pageable pageable = PageRequest.of(0, 10); // 전체 포함

        // when
        Page<ArticleResponse> result = articleService.getArticles(
                member,
                ArticlesOptionsRequest.of(null, null),
                pageable
        );

        // then
        List<ArticleResponse> content = result.getContent();
        assertSoftly(softly -> {
            softly.assertThat(content.get(0).isBookmarked()).isTrue();
            softly.assertThat(content.get(1).isBookmarked()).isFalse();
            softly.assertThat(content.get(2).isBookmarked()).isFalse();
        });
    }

    @Test
    void 아티클_상세_조회_성공_테스트() {
        // given
        Article article = articles.getFirst();
        Newsletter newsletter = newsletters.getFirst();

        // when
        ArticleDetailResponse result = articleService.getArticleDetail(article.getId(), member);

        // then
        assertSoftly(softly -> {
            softly.assertThat(result.title()).isEqualTo(article.getTitle());
            softly.assertThat(result.newsletter().name()).isEqualTo(newsletter.getName());
        });
    }

    @Test
    void 아티클_상세_조회_아티클이_존재하지_않으면_예외() {
        // when & then
        assertThatThrownBy(() -> articleService.getArticleDetail(0L, member))
                .isInstanceOf(CIllegalArgumentException.class)
                .hasFieldOrPropertyWithValue("errorDetail", ErrorDetail.ENTITY_NOT_FOUND);
    }

    @Test
    void 아티클_상세_조회_뉴스레터가_존재하지_않으면_예외() {
        // given
        Article article = Article.builder()
                .title("테스트 아티클")
                .contents("<p>테스트 내용</p>")
                .thumbnailUrl("https://example.com/test.png")
                .expectedReadTime(3)
                .contentsText("텍스트")
                .contentsSummary("테스트 요약")
                .isRead(false)
                .memberId(member.getId())
                .newsletterId(0L) // 존재하지 않는 뉴스레터 ID
                .arrivedDateTime(BASE_TIME)
                .build();
        articleRepository.save(article);

        // when & then
        assertThatThrownBy(() -> articleService.getArticleDetail(article.getId(), member))
                .isInstanceOf(CIllegalArgumentException.class)
                .hasFieldOrPropertyWithValue("errorDetail", ErrorDetail.ENTITY_NOT_FOUND);
    }

    @Test
    void 아티클_상세_조회_카테고리가_존재하지_않으면_예외() {
        // given
        NewsletterDetail newsletterDetail = TestFixture.createNewsletterDetail(false);
        newsletterDetailRepository.save(newsletterDetail);
        Newsletter newsletter = TestFixture.createNewsletter("테스트 뉴스레터", "test@example.com", 0L,
                newsletterDetail.getId());
        newsletterRepository.save(newsletter);
        Article article = TestFixture.createArticle("제목", member.getId(), newsletter.getId(), BASE_TIME);
        articleRepository.save(article);

        // when & then
        assertThatThrownBy(() -> articleService.getArticleDetail(article.getId(), member))
                .isInstanceOf(CIllegalArgumentException.class)
                .hasFieldOrPropertyWithValue("errorDetail", ErrorDetail.ENTITY_NOT_FOUND);
    }

    @Test
    void 아티클_상세_조회_멤버가_이메일의_주인이_아니면_예외() {
        //given
        Member member2 = memberRepository.save(TestFixture.createUniqueMember("nickname2", "providerId2"));

        // when & then
        assertThatThrownBy(() -> articleService.getArticleDetail(articles.getFirst().getId(), member2))
                .isInstanceOf(CIllegalArgumentException.class)
                .hasFieldOrPropertyWithValue("errorDetail", ErrorDetail.FORBIDDEN_RESOURCE);
    }

    @Test
    void 다_읽음_갱신_아티클이_존재하지_않으면_예외() {
        // when & then
        assertThatThrownBy(() -> articleService.markAsRead(0L, member))
                .isInstanceOf(CIllegalArgumentException.class)
                .hasFieldOrPropertyWithValue("errorDetail", ErrorDetail.ENTITY_NOT_FOUND);
    }

    @Test
    void 다_읽음_갱신_아티클_주인이_일치하지_않으면_예외() {
        // given
        Member otherMember = memberRepository.save(TestFixture.createUniqueMember("nickname2", "providerId2"));

        Article article = TestFixture.createArticle(
                "제목",
                member.getId(),
                newsletters.getFirst().getId(),
                BASE_TIME
        );
        articleRepository.save(article);

        // when & then
        assertThatThrownBy(() -> articleService.markAsRead(article.getId(), otherMember))
                .isInstanceOf(CIllegalArgumentException.class)
                .hasFieldOrPropertyWithValue("errorDetail", ErrorDetail.FORBIDDEN_RESOURCE);
    }

    @Test
    void 다_읽음_갱신_이미_읽은_아티클이어도_주인이_일치하지_않으면_예외() {
        // given
        Member otherMember = memberRepository.save(TestFixture.createUniqueMember("nickname2", "providerId2"));

        Article article = TestFixture.createArticle(
                "제목",
                member.getId(),
                newsletters.getFirst().getId(),
                BASE_TIME
        );
        article.markAsRead();
        articleRepository.save(article);

        // when & then
        assertThatThrownBy(() -> articleService.markAsRead(article.getId(), otherMember))
                .isInstanceOf(CIllegalArgumentException.class)
                .hasFieldOrPropertyWithValue("errorDetail", ErrorDetail.FORBIDDEN_RESOURCE);
    }

    @Test
    void 아티클을_처음_읽으면_읽음_이력에_카테고리를_함께_저장한다() {
        Article article = articles.getFirst();
        Newsletter newsletter = newsletters.getFirst();

        articleService.markAsRead(article.getId(), member);

        ArticleReadHistory history = articleReadHistoryRepository
                .findByMemberIdAndArticleId(member.getId(), article.getId())
                .orElseThrow();

        assertSoftly(softly -> {
            softly.assertThat(history.getNewsletterId()).isEqualTo(newsletter.getId());
            softly.assertThat(history.getCategoryId()).isEqualTo(newsletter.getCategoryId());
            softly.assertThat(history.getReadAt()).isNotNull();
        });
    }

    @Test
    void 이미_읽은_아티클은_읽음_이력을_중복_저장하지_않는다() {
        Article article = articles.getFirst();

        articleService.markAsRead(article.getId(), member);
        articleService.markAsRead(article.getId(), member);

        assertSoftly(softly -> {
            softly.assertThat(articleReadHistoryRepository.count()).isEqualTo(1);
        });
    }

    @Test
    void 다_읽음_갱신_시_카운트_가능한_읽음_이벤트를_발행한다() {
        // given
        Article article = articles.getFirst();

        // when
        MarkAsReadResponse result = articleService.markAsRead(article.getId(), member);

        // then
        List<MarkAsReadEvent> events = applicationEvents.stream(MarkAsReadEvent.class).toList();
        assertThat(events).hasSize(1);
        MarkAsReadEvent event = events.getFirst();
        assertSoftly(softly -> {
            softly.assertThat(result.readCountTokenConsumed()).isTrue();
            softly.assertThat(event.memberId()).isEqualTo(member.getId());
            softly.assertThat(event.articleId()).isEqualTo(article.getId());
            softly.assertThat(event.countable()).isTrue();
        });
    }

    @Test
    void 읽기_토큰을_소비하지_못하면_카운트_대상이_아닌_읽음_이벤트를_발행한다() {
        // given
        Article article = articles.getFirst();
        memberReadTokenBucketRepository.save(TestFixture.createMemberReadTokenBucket(member.getId(), 0.5, READ_AT));

        // when
        MarkAsReadResponse result = articleService.markAsRead(article.getId(), member);

        // then
        List<MarkAsReadEvent> events = applicationEvents.stream(MarkAsReadEvent.class).toList();
        assertThat(events).hasSize(1);
        MarkAsReadEvent event = events.getFirst();
        assertSoftly(softly -> {
            softly.assertThat(result.readCountTokenConsumed()).isFalse();
            softly.assertThat(event.memberId()).isEqualTo(member.getId());
            softly.assertThat(event.articleId()).isEqualTo(article.getId());
            softly.assertThat(event.countable()).isFalse();
        });
    }

    @Test
    void 전체_뉴스레터_별_아티클_개수를_조회한다() {
        // when
        ArticleNewsletterStatisticsResponse result = articleService.getArticleNewsletterStatistics(
                member,
                null
        );

        // then
        assertSoftly(softly -> {
            softly.assertThat(result.totalCount()).isEqualTo(11);

            softly.assertThat(result.newsletters().get(0).name()).isEqualTo("우테코");
            softly.assertThat(result.newsletters().get(0).articleCount()).isEqualTo(7);

            softly.assertThat(result.newsletters().get(1).name()).isEqualTo("비즈레터");
            softly.assertThat(result.newsletters().get(1).articleCount()).isEqualTo(2);

            softly.assertThat(result.newsletters().get(2).name()).isEqualTo("뉴스픽");
            softly.assertThat(result.newsletters().get(2).articleCount()).isEqualTo(1);

            softly.assertThat(result.newsletters().get(3).name()).isEqualTo("IT타임즈");
            softly.assertThat(result.newsletters().get(3).articleCount()).isEqualTo(1);
        });
    }

    @Test
    void 키워드가_빈_문자열인_경우_전체_조회한다() {
        // when
        ArticleNewsletterStatisticsResponse result = articleService.getArticleNewsletterStatistics(
                member,
                ""
        );

        // then
        assertSoftly(softly -> {
            softly.assertThat(result.totalCount()).isEqualTo(11);
            softly.assertThat(result.newsletters()).hasSize(4); // 모든 뉴스레터
        });
    }

    @Test
    void 키워드가_공백만_있는_경우_전체_조회한다() {
        // when
        ArticleNewsletterStatisticsResponse result = articleService.getArticleNewsletterStatistics(
                member,
                "   "
        );

        // then
        assertSoftly(softly -> {
            softly.assertThat(result.totalCount()).isEqualTo(11);
            softly.assertThat(result.newsletters()).hasSize(4); // 모든 뉴스레터
        });
    }

    @Test
    void 키워드_앞뒤_공백이_제거되어_검색된다() {
        // given
        Article article = TestFixture.createArticle(
                "AI 기술",
                member.getId(),
                newsletters.get(0).getId(),
                OLD_ARTICLE_TIME
        );
        articleRepository.save(article);

        // when
        ArticleNewsletterStatisticsResponse result = articleService.getArticleNewsletterStatistics(
                member,
                "  AI  "  // 앞뒤 공백
        );

        // then
        assertSoftly(softly -> {
            softly.assertThat(result.totalCount()).isEqualTo(1);
            softly.assertThat(result.newsletters()).isNotEmpty();
            softly.assertThat(result.newsletters().get(0).articleCount()).isEqualTo(1);
        });
    }

    @Test
    void 키워드에_일치하는_아티클이_없는_경우() {
        // when
        ArticleNewsletterStatisticsResponse result = articleService.getArticleNewsletterStatistics(
                member,
                "존재하지않는키워드"
        );

        // then
        assertSoftly(softly -> {
            softly.assertThat(result.totalCount()).isEqualTo(0);
            softly.assertThat(result.newsletters()).isEmpty();
        });
    }

//    @Test
//    void 대소문자_구분없이_키워드_검색이_된다() {
//        // given
//        List<Article> testArticles = List.of(
//                TestFixture.createArticle("AI Technology", member.getId(), newsletters.get(0).getId(), BASE_TIME),
//                TestFixture.createArticle("ai development", member.getId(), newsletters.get(1).getId(), BASE_TIME)
//        );
//        articleRepository.saveAll(testArticles);
//
//        // when
//        ArticleNewsletterStatisticsResponse result = articleService.getArticleNewsletterStatistics(
//                member,
//                "ai"
//        );
//
//        // then
//        assertSoftly(softly -> {
//            softly.assertThat(result.totalCount()).isEqualTo(2);
//            softly.assertThat(result.newsletters()).hasSize(2);
//        });
//    }

    @Test
    void 부분_문자열로_키워드_검색이_된다() {
        // given
        List<Article> testArticles = List.of(
                TestFixture.createArticle(
                        "프로그래밍 언어",
                        member.getId(),
                        newsletters.get(0).getId(),
                        OLD_ARTICLE_TIME
                ),
                TestFixture.createArticle(
                        "그래픽 디자인",
                        member.getId(),
                        newsletters.get(1).getId(),
                        OLD_ARTICLE_TIME
                )
        );
        articleRepository.saveAll(testArticles);

        // when
        ArticleNewsletterStatisticsResponse result = articleService.getArticleNewsletterStatistics(
                member,
                "그래"  // "프로그래밍", "그래픽" 모두 매치
        );

        // then
        assertSoftly(softly -> {
            softly.assertThat(result.totalCount()).isEqualTo(2);
            softly.assertThat(result.newsletters()).hasSize(2);
        });
    }

    @Test
    void 북마크되지_않은_아티클만_초과_정리한다() {
        // given
        Newsletter newsletter = newsletters.getFirst();

        Article bookmarkedArticle = TestFixture.createArticle(
                "북마크 아티클",
                member.getId(),
                newsletter.getId(),
                BASE_TIME.minusDays(100)
        );
        articleRepository.save(bookmarkedArticle);
        bookmarkRepository.save(Bookmark.builder()
                .articleId(bookmarkedArticle.getId())
                .memberId(member.getId())
                .build());

        List<Article> additionalArticles = IntStream.range(0, 505)
                .mapToObj(i -> TestFixture.createArticle(
                        "bulk " + i,
                        member.getId(),
                        newsletter.getId(),
                        BASE_TIME.plusMinutes(i)))
                .toList();
        articleRepository.saveAll(additionalArticles);

        Set<Long> bookmarkedArticleIds = bookmarkRepository.findAll().stream()
                .map(Bookmark::getArticleId)
                .collect(Collectors.toSet());

        long unbookmarkedBefore = articleRepository.findAll().stream()
                .filter(article -> article.getMemberId().equals(member.getId()))
                .filter(article -> !bookmarkedArticleIds.contains(article.getId()))
                .count();

        // when
        int deletedCount = articleService.cleanupExcessArticles(1000, 500);

        List<Article> remainingArticles = articleRepository.findAll().stream()
                .filter(article -> article.getMemberId().equals(member.getId()))
                .toList();
        long unbookmarkedAfter = remainingArticles.stream()
                .filter(article -> !bookmarkedArticleIds.contains(article.getId()))
                .count();

        // then
        assertSoftly(softly -> {
            softly.assertThat(unbookmarkedBefore).isGreaterThan(500);
            softly.assertThat(deletedCount).isEqualTo(unbookmarkedBefore - 500);
            softly.assertThat(unbookmarkedAfter).isEqualTo(500);
            softly.assertThat(remainingArticles)
                    .extracting(Article::getId)
                    .contains(bookmarkedArticle.getId());
        });
    }

    @Test
    void 하이라이트가_있는_아티클은_초과_정리에서_제외한다() {
        // given
        Newsletter newsletter = newsletters.getFirst();

        Article highlightedArticle = TestFixture.createArticle(
                "하이라이트 아티클",
                member.getId(),
                newsletter.getId(),
                BASE_TIME.minusDays(100)
        );
        articleRepository.save(highlightedArticle);
        highlightRepository.save(Highlight.builder()
                .highlightLocation(new HighlightLocation(0, "div[0]/p[0]", 10, "div[0]/p[0]"))
                .memberId(member.getId())
                .newsletterId(newsletter.getId())
                .articleId(highlightedArticle.getId())
                .title(highlightedArticle.getTitle())
                .color(Color.from("#ffeb3b"))
                .text("하이라이트")
                .memo("메모")
                .build());

        List<Article> additionalArticles = IntStream.range(0, 505)
                .mapToObj(index -> TestFixture.createArticle(
                        "bulk " + index,
                        member.getId(),
                        newsletter.getId(),
                        BASE_TIME.plusMinutes(index)))
                .toList();
        articleRepository.saveAll(additionalArticles);

        long articleCountBefore = articleRepository.findAll().stream()
                .filter(article -> article.getMemberId().equals(member.getId()))
                .count();

        // when
        int deletedCount = articleService.cleanupExcessArticles(1000, 500);

        List<Article> remainingArticles = articleRepository.findAll().stream()
                .filter(article -> article.getMemberId().equals(member.getId()))
                .toList();

        // then
        assertSoftly(softly -> {
            softly.assertThat(deletedCount).isEqualTo(articleCountBefore - 1 - 500);
            softly.assertThat(remainingArticles).hasSize(501);
            softly.assertThat(remainingArticles)
                    .extracting(Article::getId)
                    .contains(highlightedArticle.getId());
            softly.assertThat(highlightRepository.findAllByArticleId(highlightedArticle.getId())).hasSize(1);
        });
    }

    @Test
    void 아티클_삭제_성공시_북마크와_아티클이_삭제된다() {
        // given
        // 내 글 2개를 타겟으로, 각 글에 내 북마크 1개씩 생성
        Long article1 = articles.get(0).getId();
        Long article2 = articles.get(1).getId();

        bookmarkRepository.save(Bookmark.builder()
                .articleId(articles.get(0).getId())
                .memberId(member.getId())
                .build());
        bookmarkRepository.save(Bookmark.builder()
                .articleId(articles.get(1).getId())
                .memberId(member.getId())
                .build());
        highlightRepository.saveAll(TestFixture.createHighlightFixtures(articles));

        // 중복 ID가 들어와도 서비스에서 distinct 처리됨
        DeleteArticlesRequest req = new DeleteArticlesRequest(List.of(article1, article2, article1));

        // when
        articleService.delete(member, req);

        // then
        assertSoftly(softly -> {
            softly.assertThat(articleRepository.findById(article1)).isEmpty();
            softly.assertThat(articleRepository.findById(article2)).isEmpty();
            softly.assertThat(articleRepository.findAll().size()).isEqualTo(9);
            softly.assertThat(bookmarkRepository.findAll()).hasSize(0);
            softly.assertThat(highlightRepository.findAllByArticleId(0L)).hasSize(3); // fixture 6개 중 포함된건 3개
        });
    }

    @Test
    void 아티클_삭제_권한_없으면_예외_발생() {
        // given
        Member other = memberRepository.save(TestFixture.createUniqueMember("nickname2", "providerId2"));

        Long foreignArticleId = articleRepository.save(
                TestFixture.createArticle("남의글", other.getId(), newsletters.get(0).getId(), BASE_TIME)
        ).getId();

        Long myArticleId = articles.get(2).getId();
        bookmarkRepository.save(Bookmark.builder()
                .articleId(myArticleId)
                .memberId(member.getId())
                .build());

        DeleteArticlesRequest req = new DeleteArticlesRequest(List.of(myArticleId, foreignArticleId));

        // when & then
        assertThatThrownBy(() -> articleService.delete(member, req))
                .isInstanceOf(UnauthorizedException.class)
                .hasFieldOrPropertyWithValue("errorDetail", ErrorDetail.FORBIDDEN_RESOURCE);

        assertSoftly(softly -> {
            softly.assertThat(articleRepository.findById(myArticleId)).isPresent();
            softly.assertThat(articleRepository.findById(foreignArticleId)).isPresent();
            softly.assertThat(bookmarkRepository.findAll()).hasSize(1);
        });
    }

    @Test
    void 키워드가_null일_때_countWithoutKeyword가_호출된다() {
        // when
        List<ArticleCountPerNewsletterResponse> result = articleRepository.countPerNewsletter(member.getId(), null);

        // then
        assertSoftly(softly -> {
            softly.assertThat(result).hasSize(4); // 모든 뉴스레터
            softly.assertThat(result.get(0).articleCount()).isEqualTo(7); // 우테코
            softly.assertThat(result.get(1).articleCount()).isEqualTo(2); // 비즈레터
        });
    }

    @Test
    void 키워드가_공백일_때_countWithoutKeyword가_호출된다() {
        // when
        List<ArticleCountPerNewsletterResponse> result = articleRepository.countPerNewsletter(member.getId(), "   ");

        // then
        assertSoftly(softly -> {
            softly.assertThat(result).hasSize(4); // 모든 뉴스레터
            softly.assertThat(result.get(0).articleCount()).isEqualTo(7); // 우테코
            softly.assertThat(result.get(1).articleCount()).isEqualTo(2); // 비즈레터
        });
    }

    @Test
    void 키워드가_있을_때_countWithKeyword가_호출된다() {
        // given
        Newsletter targetNewsletter = newsletters.get(0); // 뉴스픽
        LocalDateTime sixDaysAgo = OLD_ARTICLE_TIME;
        Article article = TestFixture.createArticle("검색 테스트 아티클", member.getId(), targetNewsletter.getId(), sixDaysAgo);
        articleRepository.save(article);

        // when
        List<ArticleCountPerNewsletterResponse> result = articleRepository.countPerNewsletter(member.getId(), "검색");

        // then
        assertSoftly(softly -> {
            softly.assertThat(result).isNotEmpty();
            softly.assertThat(result.stream()
                    .anyMatch(r -> r.name().equals(targetNewsletter.getName()) && r.articleCount() > 0)).isTrue();
        });
    }

}
