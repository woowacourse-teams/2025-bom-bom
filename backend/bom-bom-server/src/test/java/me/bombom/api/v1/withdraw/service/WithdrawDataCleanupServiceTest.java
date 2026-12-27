package me.bombom.api.v1.withdraw.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import me.bombom.api.v1.TestFixture;
import me.bombom.api.v1.article.domain.Article;
import me.bombom.api.v1.article.domain.ArticleArrivalNotification;
import me.bombom.api.v1.article.domain.ArticleArrivalNotificationFailed;
import me.bombom.api.v1.article.domain.ArticleReadHistory;
import me.bombom.api.v1.article.repository.ArticleArrivalNotificationFailedRepository;
import me.bombom.api.v1.article.repository.ArticleArrivalNotificationRepository;
import me.bombom.api.v1.article.repository.ArticleReadHistoryRepository;
import me.bombom.api.v1.article.repository.ArticleRepository;
import me.bombom.api.v1.badge.domain.StreakBadge;
import me.bombom.api.v1.bomi.domain.Bomi;
import me.bombom.api.v1.bomi.domain.BomiItemOwnership;
import me.bombom.api.v1.bomi.domain.BomiLook;
import me.bombom.api.v1.bomi.domain.BomiPose;
import me.bombom.api.v1.bomi.repository.BomiItemOwnershipRepository;
import me.bombom.api.v1.bomi.repository.BomiRepository;
import me.bombom.api.v1.badge.repository.BadgeRepository;
import me.bombom.api.v1.challenge.domain.ChallengeComment;
import me.bombom.api.v1.challenge.domain.ChallengeCommentLike;
import me.bombom.api.v1.challenge.domain.ChallengeCommentReply;
import me.bombom.api.v1.challenge.domain.ChallengeDailyGuideComment;
import me.bombom.api.v1.challenge.domain.ChallengeParticipant;
import me.bombom.api.v1.challenge.domain.ChallengeReview;
import me.bombom.api.v1.challenge.dto.request.CreateCommentReplyRequest;
import me.bombom.api.v1.challenge.repository.ChallengeCommentLikeRepository;
import me.bombom.api.v1.challenge.repository.ChallengeCommentReplyRepository;
import me.bombom.api.v1.challenge.repository.ChallengeCommentRepository;
import me.bombom.api.v1.challenge.repository.ChallengeDailyGuideCommentRepository;
import me.bombom.api.v1.challenge.repository.ChallengeParticipantRepository;
import me.bombom.api.v1.challenge.repository.ChallengeReviewRepository;
import me.bombom.api.v1.challenge.service.ChallengeCommentReplyService;
import me.bombom.api.v1.challenge.service.ChallengeCommentService;
import me.bombom.api.v1.coupon.domain.CouponIssue;
import me.bombom.api.v1.coupon.repository.CouponIssueRepository;
import me.bombom.api.v1.image.domain.ImageUploadBucketKey;
import me.bombom.api.v1.image.repository.ImageUploadTokenBucketRepository;
import me.bombom.api.v1.league.domain.LeagueDemotionNotification;
import me.bombom.api.v1.league.domain.LeagueMember;
import me.bombom.api.v1.league.domain.LeagueTier;
import me.bombom.api.v1.league.domain.MemberLeague;
import me.bombom.api.v1.league.repository.LeagueDemotionNotificationRepository;
import me.bombom.api.v1.league.repository.LeagueMemberRepository;
import me.bombom.api.v1.league.repository.MemberLeagueRepository;
import me.bombom.api.v1.literacyquiz.domain.LiteracyQuizAttempt;
import me.bombom.api.v1.literacyquiz.domain.LiteracyQuizPlatform;
import me.bombom.api.v1.literacyquiz.repository.LiteracyQuizAttemptRepository;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.domain.MemberFcmToken;
import me.bombom.api.v1.member.domain.MemberNotificationSetting;
import me.bombom.api.v1.member.repository.MemberFcmTokenRepository;
import me.bombom.api.v1.member.repository.MemberNotificationSettingRepository;
import me.bombom.api.v1.member.repository.MemberRepository;
import me.bombom.api.v1.nativenewsletter.maeilmail.domain.MaeilMailSentContent;
import me.bombom.api.v1.nativenewsletter.maeilmail.repository.MaeilMailSentContentRepository;
import me.bombom.api.v1.reading.domain.DailyReadingRank;
import me.bombom.api.v1.reading.domain.MemberReadTokenBucket;
import me.bombom.api.v1.reading.domain.ReadingRankingType;
import me.bombom.api.v1.reading.repository.DailyReadingRankRepository;
import me.bombom.api.v1.reading.repository.MemberReadTokenBucketRepository;
import me.bombom.api.v1.signupsource.domain.MemberSignupSource;
import me.bombom.api.v1.signupsource.domain.SignupSource;
import me.bombom.api.v1.signupsource.repository.MemberSignupSourceRepository;
import me.bombom.api.v1.subscribe.domain.NewsletterSubscriptionCount;
import me.bombom.api.v1.subscribe.domain.Subscribe;
import me.bombom.api.v1.subscribe.repository.NewsletterSubscriptionCountRepository;
import me.bombom.api.v1.subscribe.repository.SubscribeRepository;
import me.bombom.support.integration.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@IntegrationTest
class WithdrawDataCleanupServiceTest {

    @Autowired
    private WithdrawDataCleanupService withdrawDataCleanupService;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private LeagueMemberRepository leagueMemberRepository;

    @Autowired
    private MemberLeagueRepository memberLeagueRepository;

    @Autowired
    private LeagueDemotionNotificationRepository leagueDemotionNotificationRepository;

    @Autowired
    private DailyReadingRankRepository dailyReadingRankRepository;

    @Autowired
    private BadgeRepository badgeRepository;

    @Autowired
    private BomiRepository bomiRepository;

    @Autowired
    private BomiItemOwnershipRepository bomiItemOwnershipRepository;

    @Autowired
    private CouponIssueRepository couponIssueRepository;

    @Autowired
    private ChallengeParticipantRepository challengeParticipantRepository;

    @Autowired
    private ChallengeCommentRepository challengeCommentRepository;

    @Autowired
    private ChallengeCommentLikeRepository challengeCommentLikeRepository;

    @Autowired
    private ChallengeCommentReplyRepository challengeCommentReplyRepository;

    @Autowired
    private ChallengeReviewRepository challengeReviewRepository;

    @Autowired
    private ChallengeCommentService challengeCommentService;

    @Autowired
    private ChallengeCommentReplyService challengeCommentReplyService;

    @Autowired
    private MemberReadTokenBucketRepository memberReadTokenBucketRepository;

    @Autowired
    private ImageUploadTokenBucketRepository imageUploadTokenBucketRepository;

    @Autowired
    private ArticleReadHistoryRepository articleReadHistoryRepository;

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private MemberFcmTokenRepository memberFcmTokenRepository;

    @Autowired
    private ArticleArrivalNotificationRepository articleArrivalNotificationRepository;

    @Autowired
    private ArticleArrivalNotificationFailedRepository articleArrivalNotificationFailedRepository;

    @Autowired
    private ChallengeDailyGuideCommentRepository challengeDailyGuideCommentRepository;

    @Autowired
    private MaeilMailSentContentRepository maeilMailSentContentRepository;

    @Autowired
    private MemberNotificationSettingRepository memberNotificationSettingRepository;

    @Autowired
    private SubscribeRepository subscribeRepository;

    @Autowired
    private NewsletterSubscriptionCountRepository newsletterSubscriptionCountRepository;

    @Autowired
    private MemberSignupSourceRepository memberSignupSourceRepository;

    @Autowired
    private LiteracyQuizAttemptRepository literacyQuizAttemptRepository;

    @Test
    void 탈퇴하면_문해력_평가_시도의_회원_연결만_끊고_기록은_남긴다() {
        // given
        Member member = memberRepository.save(TestFixture.uniqueMemberFixture());
        LiteracyQuizAttempt attempt = literacyQuizAttemptRepository.save(LiteracyQuizAttempt.builder()
                .attemptCode("WDRAWN23")
                .visitorId("visitor-withdraw")
                .memberId(member.getId())
                .platform(LiteracyQuizPlatform.WEB)
                .ranked(true)
                .startedAt(LocalDateTime.of(2026, 11, 28, 12, 0))
                .build());

        // when
        withdrawDataCleanupService.cleanupByMemberId(member.getId());

        // then
        LiteracyQuizAttempt cleaned = literacyQuizAttemptRepository.findById(attempt.getId()).orElseThrow();
        assertSoftly(softly -> {
            softly.assertThat(cleaned.getMemberId()).isNull();
            softly.assertThat(cleaned.getVisitorId()).isEqualTo("visitor-withdraw");
        });
    }

    @Test
    void 탈퇴하면_리그_기록과_단계를_지우고_다른_조원의_기록은_남긴다() {
        // given
        Member withdrawer = memberRepository.save(TestFixture.uniqueMemberFixture());
        Member groupMember = memberRepository.save(TestFixture.uniqueMemberFixture());
        saveLeagueMember(withdrawer);
        saveLeagueMember(groupMember);

        // when
        boolean isSucceeded = withdrawDataCleanupService.cleanupByMemberId(withdrawer.getId());

        // then
        assertSoftly(softly -> {
            softly.assertThat(isSucceeded).isTrue();
            softly.assertThat(leagueMemberRepository.findAll()).extracting(LeagueMember::getMemberId)
                    .containsExactly(groupMember.getId());
            softly.assertThat(memberLeagueRepository.findAll()).extracting(MemberLeague::getMemberId)
                    .containsExactly(groupMember.getId());
            softly.assertThat(leagueDemotionNotificationRepository.findAll())
                    .extracting(LeagueDemotionNotification::getMemberId)
                    .containsExactly(groupMember.getId());
        });
    }

    private void saveLeagueMember(Member member) {
        memberLeagueRepository.save(MemberLeague.join(member.getId()));
        LeagueMember leagueMember = leagueMemberRepository.save(LeagueMember.builder()
                .weekId(1L)
                .memberId(member.getId())
                .groupId(1L)
                .reachedAt(LocalDateTime.of(2026, 12, 28, 0, 0))
                .build());
        leagueDemotionNotificationRepository.save(
                LeagueDemotionNotification.createPending(leagueMember, LeagueTier.GOLD)
        );
    }

    @Test
    void 탈퇴하면_날마다_남긴_읽기_순위를_지운다() {
        // given
        Member withdrawer = memberRepository.save(TestFixture.uniqueMemberFixture());
        dailyReadingRankRepository.save(DailyReadingRank.builder()
                .rankingType(ReadingRankingType.MONTHLY)
                .rankedDate(LocalDate.of(2026, 12, 25))
                .memberId(withdrawer.getId())
                .rankOrder(1L)
                .build());

        // when
        withdrawDataCleanupService.cleanupByMemberId(withdrawer.getId());

        // then
        assertThat(dailyReadingRankRepository.count()).isZero();
    }

    @Test
    void 탈퇴하면_가입_경로_직접_입력만_지우고_가입_경로는_남긴다() {
        // given
        Member member = memberRepository.save(TestFixture.uniqueMemberFixture());
        memberSignupSourceRepository.save(MemberSignupSource.builder()
                .memberId(member.getId())
                .source(SignupSource.ETC)
                .detail("학교 커뮤니티")
                .build());

        // when
        withdrawDataCleanupService.cleanupByMemberId(member.getId());

        // then
        List<MemberSignupSource> signupSources = memberSignupSourceRepository.findAll().stream()
                .filter(signupSource -> signupSource.getMemberId().equals(member.getId()))
                .toList();
        assertSoftly(softly -> {
            softly.assertThat(signupSources).hasSize(1);
            softly.assertThat(signupSources.getFirst().getSource()).isEqualTo(SignupSource.ETC);
            softly.assertThat(signupSources.getFirst().getDetail()).isNull();
        });
    }

    @Test
    void 탈퇴_회원의_모든_도메인_데이터가_삭제된다() {
        // given
        Member member = memberRepository.save(TestFixture.uniqueMemberFixture());
        Long memberId = member.getId();
        Member otherMember = memberRepository.save(TestFixture.uniqueMemberFixture());
        Article withdrawerArticle = articleRepository.save(TestFixture.createArticle(
                "탈퇴 회원 아티클",
                memberId,
                1L,
                LocalDateTime.now()
        ));
        Article othersArticle = articleRepository.save(TestFixture.createArticle(
                "다른 회원 아티클",
                otherMember.getId(),
                1L,
                LocalDateTime.now()
        ));

        badgeRepository.save(StreakBadge.builder().memberId(memberId).streakDayCount(3).build());
        couponIssueRepository.save(CouponIssue.of(memberId, "쿠폰", "https://image"));
        challengeReviewRepository.save(ChallengeReview.builder()
                .memberId(memberId)
                .challengeId(1L)
                .comment("좋았어요")
                .isPrivate(false)
                .build());
        memberReadTokenBucketRepository.save(MemberReadTokenBucket.builder()
                .memberId(memberId)
                .tokens(5)
                .updatedAt(LocalDateTime.now())
                .build());
        imageUploadTokenBucketRepository.save(TestFixture.createImageUploadTokenBucket(
                ImageUploadBucketKey.fromMemberId(memberId).value(), 5, LocalDateTime.now()));
        articleReadHistoryRepository.save(ArticleReadHistory.builder()
                .memberId(memberId)
                .articleId(1L)
                .newsletterId(1L)
                .categoryId(1L)
                .readAt(LocalDateTime.now())
                .build());
        memberFcmTokenRepository.save(MemberFcmToken.builder()
                .memberId(memberId)
                .deviceUuid("device-uuid")
                .fcmToken("fcm-token")
                .isNotificationEnabled(true)
                .build());
        articleArrivalNotificationRepository.save(ArticleArrivalNotification.builder()
                .memberId(memberId)
                .articleId(1L)
                .newsletterName("뉴스레터")
                .articleTitle("제목")
                .build());
        articleArrivalNotificationFailedRepository.save(ArticleArrivalNotificationFailed.builder()
                .originalNotificationId(1L)
                .memberId(memberId)
                .articleId(1L)
                .newsletterName("뉴스레터")
                .articleTitle("제목")
                .finalAttempts(3)
                .failedAt(LocalDateTime.now())
                .build());

        ChallengeParticipant participant = challengeParticipantRepository.save(ChallengeParticipant.builder()
                .challengeId(1L)
                .memberId(memberId)
                .build());
        ChallengeComment comment = challengeCommentRepository.save(ChallengeComment.builder()
                .newsletterId(1L)
                .participantId(participant.getId())
                .articleTitle("제목")
                .comment("댓글")
                .build());
        challengeCommentLikeRepository.save(ChallengeCommentLike.builder()
                .participantId(participant.getId())
                .commentId(comment.getId())
                .build());
        ChallengeCommentReply reply = challengeCommentReplyRepository.save(ChallengeCommentReply.builder()
                .commentId(comment.getId())
                .participantId(participant.getId())
                .reply("답글")
                .build());
        challengeDailyGuideCommentRepository.save(ChallengeDailyGuideComment.builder()
                .guideId(1L)
                .participantId(participant.getId())
                .content("데일리 가이드 댓글")
                .build());
        maeilMailSentContentRepository.save(MaeilMailSentContent.builder()
                .memberId(memberId)
                .topicId(1L)
                .contentId(1L)
                .build());
        memberNotificationSettingRepository.save(MemberNotificationSetting.builder()
                .memberId(memberId)
                .category("ARTICLE_ARRIVAL")
                .isEnabled(true)
                .build());

        // when
        boolean isSucceeded = withdrawDataCleanupService.cleanupByMemberId(memberId);

        // then
        Long participantId = participant.getId();
        Long commentId = comment.getId();
        assertSoftly(softly -> {
            softly.assertThat(isSucceeded).isTrue();
            softly.assertThat(badgeRepository.countByMemberId(memberId)).isZero();
            softly.assertThat(couponIssueRepository.findByMemberId(memberId)).isEmpty();
            softly.assertThat(challengeParticipantRepository.countByMemberId(memberId)).isEqualTo(1);
            softly.assertThat(challengeReviewRepository.findByChallengeIdAndMemberId(1L, memberId)).isEmpty();
            softly.assertThat(challengeCommentRepository.findIdsByParticipantIdIn(List.of(participantId)))
                    .containsExactly(commentId);
            softly.assertThat(challengeCommentReplyRepository.findById(reply.getId())).isPresent();
            softly.assertThat(challengeCommentLikeRepository.existsByParticipantIdAndCommentId(participantId, commentId))
                    .isFalse();
            softly.assertThat(memberReadTokenBucketRepository.findById(memberId)).isEmpty();
            softly.assertThat(imageUploadTokenBucketRepository.findById(
                    ImageUploadBucketKey.fromMemberId(memberId).value())).isEmpty();
            softly.assertThat(articleReadHistoryRepository.countByMemberId(memberId)).isZero();
            softly.assertThat(memberFcmTokenRepository.count()).isZero();
            softly.assertThat(articleArrivalNotificationRepository.count()).isZero();
            softly.assertThat(articleArrivalNotificationFailedRepository.count()).isZero();
            softly.assertThat(articleRepository.findById(withdrawerArticle.getId())).isEmpty();
            softly.assertThat(articleRepository.findById(othersArticle.getId())).isPresent();
            softly.assertThat(challengeDailyGuideCommentRepository.count()).isZero();
            softly.assertThat(maeilMailSentContentRepository.count()).isZero();
            softly.assertThat(memberNotificationSettingRepository.count()).isZero();
        });
    }

    @Test
    void 탈퇴_회원이_타인_댓글에_남긴_좋아요는_삭제하고_답글은_보존한다() {
        // given
        Member withdrawer = memberRepository.save(TestFixture.uniqueMemberFixture());
        Member other = memberRepository.save(TestFixture.uniqueMemberFixture());

        ChallengeParticipant otherParticipant = challengeParticipantRepository.save(ChallengeParticipant.builder()
                .challengeId(1L)
                .memberId(other.getId())
                .build());
        ChallengeComment othersComment = challengeCommentRepository.save(ChallengeComment.builder()
                .newsletterId(1L)
                .participantId(otherParticipant.getId())
                .articleTitle("제목")
                .comment("타인의 댓글")
                .build());

        ChallengeParticipant withdrawerParticipant = challengeParticipantRepository.save(ChallengeParticipant.builder()
                .challengeId(1L)
                .memberId(withdrawer.getId())
                .build());
        // 실제 좋아요/답글 생성 플로우로 대상 댓글의 카운터를 1씩 증가시킨다.
        challengeCommentService.addChallengeCommentLike(withdrawer.getId(), 1L, othersComment.getId());
        challengeCommentReplyService.createCommentReply(
                1L, othersComment.getId(), withdrawer.getId(), new CreateCommentReplyRequest("답글", false));

        // when
        boolean isSucceeded = withdrawDataCleanupService.cleanupByMemberId(withdrawer.getId());

        // then
        ChallengeComment updated = challengeCommentRepository.findById(othersComment.getId()).orElseThrow();
        assertSoftly(softly -> {
            softly.assertThat(isSucceeded).isTrue();
            softly.assertThat(updated.getLikeCount()).isEqualTo(1);
            softly.assertThat(updated.getReplyCount()).isEqualTo(1);
            softly.assertThat(challengeCommentLikeRepository.existsByParticipantIdAndCommentId(
                    withdrawerParticipant.getId(), othersComment.getId())).isFalse();
            softly.assertThat(challengeCommentReplyRepository.count()).isEqualTo(1);
        });
    }

    @Test
    void 회원_삭제_이후_탈퇴_정리가_실행되어도_구독자_수는_전달받은_생년월일로_감소한다() {
        // given
        LocalDateTime birthDateTime = LocalDateTime.of(2001, 1, 1, 0, 0);
        Member member = memberRepository.save(Member.builder()
                .provider("apple")
                .providerId("withdraw-subscription")
                .email("withdraw-subscription@bombom.news")
                .nickname("withdraw-sub")
                .gender(me.bombom.api.v1.member.enums.Gender.FEMALE)
                .birthDate(birthDateTime.toLocalDate())
                .roleId(1L)
                .build());
        Long memberId = member.getId();

        subscribeRepository.save(Subscribe.builder()
                .memberId(memberId)
                .newsletterId(1L)
                .build());
        newsletterSubscriptionCountRepository.save(NewsletterSubscriptionCount.builder()
                .newsletterId(1L)
                .total(1)
                .age20s(1)
                .build());

        memberRepository.delete(member);

        // when
        boolean isSucceeded = withdrawDataCleanupService.cleanupByMemberId(memberId, birthDateTime.toLocalDate());

        // then
        NewsletterSubscriptionCount count = newsletterSubscriptionCountRepository.findAll().getFirst();
        assertSoftly(softly -> {
            softly.assertThat(isSucceeded).isTrue();
            softly.assertThat(subscribeRepository.countByMemberId(memberId)).isZero();
            softly.assertThat(count.getTotal()).isZero();
            softly.assertThat(count.getAge20s()).isZero();
        });
    }

    @Test
    void 탈퇴하면_봄이와_보유_아이템을_지우고_다른_회원의_봄이는_남긴다() {
        // given
        Member withdrawer = memberRepository.save(TestFixture.uniqueMemberFixture());
        Member other = memberRepository.save(TestFixture.uniqueMemberFixture());
        saveBomi(withdrawer);
        saveBomi(other);
        bomiItemOwnershipRepository.save(BomiItemOwnership.builder()
                .memberId(withdrawer.getId())
                .itemId(8L)
                .build());

        // when
        boolean isSucceeded = withdrawDataCleanupService.cleanupByMemberId(withdrawer.getId());

        // then
        assertSoftly(softly -> {
            softly.assertThat(isSucceeded).isTrue();
            softly.assertThat(bomiRepository.findAll()).extracting(Bomi::getMemberId).containsExactly(other.getId());
            softly.assertThat(bomiItemOwnershipRepository.findAllByMemberId(withdrawer.getId())).isEmpty();
        });
    }

    private void saveBomi(Member member) {
        bomiRepository.save(Bomi.builder()
                .memberId(member.getId())
                .look(BomiLook.builder()
                        .pose(BomiPose.STANDING)
                        .hairItemId(1L)
                        .faceItemId(3L)
                        .topItemId(5L)
                        .bottomItemId(6L)
                        .shoesItemId(7L)
                        .build())
                .build());
    }
}
