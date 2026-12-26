package me.bombom.api.v1.newsletter.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import me.bombom.api.v1.TestFixture;
import me.bombom.api.v1.article.domain.Article;
import me.bombom.api.v1.article.repository.ArticleReadHistoryRepository;
import me.bombom.api.v1.article.repository.ArticleRepository;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.enums.Gender;
import me.bombom.api.v1.member.repository.MemberRepository;
import me.bombom.api.v1.newsletter.domain.Newsletter;
import me.bombom.api.v1.newsletter.domain.NewsletterDailyReceipt;
import me.bombom.api.v1.newsletter.domain.NewsletterPublicationStatus;
import me.bombom.api.v1.newsletter.domain.NewsletterRanking;
import me.bombom.api.v1.newsletter.domain.NewsletterRankingAgeGroup;
import me.bombom.api.v1.newsletter.domain.NewsletterRankingSort;
import me.bombom.api.v1.newsletter.repository.NewsletterDailyReceiptRepository;
import me.bombom.api.v1.newsletter.repository.NewsletterRankingRepository;
import me.bombom.api.v1.newsletter.repository.NewsletterRepository;
import me.bombom.api.v1.subscribe.domain.Subscribe;
import me.bombom.api.v1.subscribe.repository.SubscribeRepository;
import me.bombom.support.integration.IntegrationTest;
import me.bombom.support.time.MutableClock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@IntegrationTest
class NewsletterRankingAggregationServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 28);
    private static final LocalDate YESTERDAY = TODAY.minusDays(1);
    private static final LocalDate FIRST_COUNTED_DATE = TODAY.minusDays(30);
    private static final LocalDate BORN_IN_1990 = LocalDate.of(1990, 5, 1);
    private static final LocalDate BORN_IN_2000 = LocalDate.of(2000, 5, 1);

    @Autowired
    private NewsletterRankingAggregationService newsletterRankingAggregationService;

    @Autowired
    private NewsletterRankingRepository newsletterRankingRepository;

    @Autowired
    private NewsletterDailyReceiptRepository newsletterDailyReceiptRepository;

    @Autowired
    private NewsletterRepository newsletterRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private SubscribeRepository subscribeRepository;

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private ArticleReadHistoryRepository articleReadHistoryRepository;

    @Autowired
    private MutableClock clock;

    private long nextDetailId = 1L;

    @BeforeEach
    void setUp() {
        clock.setDate(TODAY);
    }

    @Test
    void 구독자_순위는_전체와_연령대별로_따로_매긴다() {
        Newsletter popular = createNewsletter("모두가보는", NewsletterPublicationStatus.ACTIVE);
        Newsletter forThirties = createNewsletter("삼십대가보는", NewsletterPublicationStatus.ACTIVE);
        Newsletter suspended = createNewsletter("휴재중", NewsletterPublicationStatus.SUSPENDED);
        subscribe(popular, createMember(BORN_IN_2000), createMember(BORN_IN_2000), createMember(null));
        subscribe(forThirties, createMember(BORN_IN_1990), createMember(BORN_IN_1990));
        subscribe(popular, createMember(BORN_IN_1990));
        subscribe(suspended, createMember(BORN_IN_1990), createMember(BORN_IN_1990), createMember(BORN_IN_1990));

        newsletterRankingAggregationService.rankTodayIfAbsent();

        assertSoftly(softly -> {
            softly.assertThat(findRankings(NewsletterRankingSort.SUBSCRIBER_COUNT))
                    .extracting(
                            NewsletterRanking::getAgeGroup,
                            NewsletterRanking::getNewsletterId,
                            NewsletterRanking::getRankOrder
                    )
                    .containsExactlyInAnyOrder(
                            tuple(NewsletterRankingAgeGroup.ALL, popular.getId(), 1),
                            tuple(NewsletterRankingAgeGroup.ALL, forThirties.getId(), 2),
                            tuple(NewsletterRankingAgeGroup.AGE20S, popular.getId(), 1),
                            tuple(NewsletterRankingAgeGroup.AGE30S, forThirties.getId(), 1),
                            tuple(NewsletterRankingAgeGroup.AGE30S, popular.getId(), 2)
                    );
            softly.assertThat(findRankings(NewsletterRankingSort.READ_RATE)).isEmpty();
        });
    }

    @Test
    void 부하_테스트_계정의_구독은_세지_않는다() {
        Newsletter newsletter = createNewsletter("뉴스레터", NewsletterPublicationStatus.ACTIVE);
        subscribe(newsletter, memberRepository.save(Member.builder()
                .provider(Member.LOAD_TEST_PROVIDER)
                .providerId("loadtest-1")
                .email("loadtest@bombom.news")
                .nickname("loadtest1")
                .gender(Gender.NONE)
                .roleId(1L)
                .build()));

        newsletterRankingAggregationService.rankTodayIfAbsent();

        assertThat(newsletterRankingRepository.count()).isZero();
    }

    @Test
    void 받은_글은_어제까지_30일을_날마다_세고_읽고_지운_글도_포함한다() {
        Newsletter newsletter = createNewsletter("뉴스레터", NewsletterPublicationStatus.ACTIVE);
        Member member = createMember(BORN_IN_1990);
        Member noBirthDate = createMember(null);
        receive(newsletter, member, FIRST_COUNTED_DATE.minusDays(1).atTime(23, 59));
        receive(newsletter, member, FIRST_COUNTED_DATE.atStartOfDay());
        receive(newsletter, member, YESTERDAY.atTime(7, 0));
        Article readAndDeleted = receive(newsletter, member, YESTERDAY.atTime(8, 0));
        receive(newsletter, noBirthDate, YESTERDAY.atTime(9, 0));
        receive(newsletter, member, TODAY.atTime(0, 1));
        read(readAndDeleted, member, newsletter);
        articleRepository.deleteById(readAndDeleted.getId());

        newsletterRankingAggregationService.rankTodayIfAbsent();

        assertThat(newsletterDailyReceiptRepository.findAll())
                .extracting(
                        NewsletterDailyReceipt::getArrivedDate,
                        NewsletterDailyReceipt::getBirthYear,
                        NewsletterDailyReceipt::getReceivedCount
                )
                .containsExactlyInAnyOrder(
                        tuple(FIRST_COUNTED_DATE, 1990, 1),
                        tuple(YESTERDAY, 1990, 2),
                        tuple(YESTERDAY, 0, 1)
                );
    }

    @Test
    void 이미_센_날은_다시_세지_않아_나중에_지운_글도_받은_글로_남는다() {
        Newsletter newsletter = createNewsletter("뉴스레터", NewsletterPublicationStatus.ACTIVE);
        Member member = createMember(BORN_IN_1990);
        Article deletedLater = receive(newsletter, member, YESTERDAY.atTime(7, 0));
        newsletterRankingAggregationService.rankTodayIfAbsent();
        articleRepository.deleteById(deletedLater.getId());
        receive(newsletter, member, TODAY.atTime(7, 0));
        clock.setDate(TODAY.plusDays(1));

        newsletterRankingAggregationService.rankTodayIfAbsent();

        assertThat(newsletterDailyReceiptRepository.findAll())
                .extracting(NewsletterDailyReceipt::getArrivedDate, NewsletterDailyReceipt::getReceivedCount)
                .containsExactlyInAnyOrder(tuple(YESTERDAY, 1), tuple(TODAY, 1));
    }

    @Test
    void 열독률_순위는_30일_안에_도착한_글의_읽은_비율로_매긴다() {
        Newsletter wellRead = createNewsletter("잘읽히는", NewsletterPublicationStatus.ACTIVE);
        Newsletter barelyRead = createNewsletter("덜읽히는", NewsletterPublicationStatus.ACTIVE);
        Newsletter fewReceived = createNewsletter("받은글이적은", NewsletterPublicationStatus.ACTIVE);
        Member member = createMember(BORN_IN_1990);
        Article oldArticle = receive(barelyRead, member, FIRST_COUNTED_DATE.minusDays(1).atTime(9, 0));
        read(oldArticle, member, barelyRead);
        Article wellReadArticle = receive(wellRead, member, YESTERDAY.atTime(7, 0));
        read(wellReadArticle, member, wellRead);
        receive(barelyRead, member, YESTERDAY.atTime(7, 1));
        Article fewReceivedArticle = receive(fewReceived, member, YESTERDAY.atTime(7, 2));
        read(fewReceivedArticle, member, fewReceived);
        saveReceipt(wellRead, 299);
        saveReceipt(barelyRead, 299);
        saveReceipt(fewReceived, 298);

        newsletterRankingAggregationService.rankTodayIfAbsent();

        assertThat(findRankings(NewsletterRankingSort.READ_RATE))
                .extracting(
                        NewsletterRanking::getAgeGroup,
                        NewsletterRanking::getNewsletterId,
                        NewsletterRanking::getRankOrder
                )
                .containsExactlyInAnyOrder(
                        tuple(NewsletterRankingAgeGroup.ALL, wellRead.getId(), 1),
                        tuple(NewsletterRankingAgeGroup.ALL, barelyRead.getId(), 2),
                        tuple(NewsletterRankingAgeGroup.AGE30S, wellRead.getId(), 1),
                        tuple(NewsletterRankingAgeGroup.AGE30S, barelyRead.getId(), 2)
                );
    }

    @Test
    void 하루에_한_번만_매기고_바로_앞_순위까지만_남긴다() {
        Newsletter newsletter = createNewsletter("뉴스레터", NewsletterPublicationStatus.ACTIVE);
        subscribe(newsletter, createMember(null));
        for (int day = 0; day < 3; day++) {
            clock.setDate(TODAY.plusDays(day));
            newsletterRankingAggregationService.rankTodayIfAbsent();
            newsletterRankingAggregationService.rankTodayIfAbsent();
        }

        assertThat(newsletterRankingRepository.findAll())
                .extracting(NewsletterRanking::getRankedDate)
                .containsExactlyInAnyOrder(TODAY.plusDays(1), TODAY.plusDays(2));
    }

    private Newsletter createNewsletter(String name, NewsletterPublicationStatus status) {
        return newsletterRepository.save(Newsletter.builder()
                .name(name)
                .description("설명")
                .imageUrl("https://cdn.bombom.news/logo.png")
                .email(name + "@letter.com")
                .categoryId(1L)
                .detailId(nextDetailId++)
                .status(status)
                .build());
    }

    private Member createMember(LocalDate birthDate) {
        Member member = TestFixture.uniqueMemberFixture();
        return memberRepository.save(Member.builder()
                .provider(member.getProvider())
                .providerId(member.getProviderId())
                .email(member.getEmail())
                .nickname(member.getNickname())
                .birthDate(birthDate)
                .gender(member.getGender())
                .roleId(member.getRoleId())
                .build());
    }

    private void subscribe(Newsletter newsletter, Member... members) {
        List<Subscribe> subscribes = new ArrayList<>();
        for (Member member : members) {
            subscribes.add(Subscribe.builder()
                    .newsletterId(newsletter.getId())
                    .memberId(member.getId())
                    .build());
        }
        subscribeRepository.saveAll(subscribes);
    }

    private Article receive(Newsletter newsletter, Member member, LocalDateTime arrivedAt) {
        return articleRepository.save(
                TestFixture.createArticle("글", member.getId(), newsletter.getId(), arrivedAt)
        );
    }

    private void read(Article article, Member member, Newsletter newsletter) {
        articleReadHistoryRepository.save(TestFixture.createArticleReadHistory(
                member,
                article.getId(),
                newsletter,
                article.getArrivedDateTime().plusHours(1)
        ));
    }

    /**
     * 글을 300개씩 만들지 않으려고 그제까지 받은 글은 이미 센 것으로 둔다.
     */
    private void saveReceipt(Newsletter newsletter, int receivedCount) {
        newsletterDailyReceiptRepository.save(NewsletterDailyReceipt.builder()
                .arrivedDate(YESTERDAY.minusDays(1))
                .newsletterId(newsletter.getId())
                .birthYear(BORN_IN_1990.getYear())
                .receivedCount(receivedCount)
                .build());
    }

    private List<NewsletterRanking> findRankings(NewsletterRankingSort sortType) {
        return newsletterRankingRepository.findAll()
                .stream()
                .filter(ranking -> ranking.getSortType() == sortType)
                .toList();
    }
}
