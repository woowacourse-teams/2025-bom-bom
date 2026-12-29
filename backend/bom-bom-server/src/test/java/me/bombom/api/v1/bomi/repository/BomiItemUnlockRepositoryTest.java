package me.bombom.api.v1.bomi.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import me.bombom.api.v1.TestFixture;
import me.bombom.api.v1.badge.domain.BadgeGrade;
import me.bombom.api.v1.badge.domain.ChallengeBadge;
import me.bombom.api.v1.badge.domain.StreakBadge;
import me.bombom.api.v1.badge.repository.BadgeRepository;
import me.bombom.api.v1.bomi.domain.BomiItem;
import me.bombom.api.v1.bomi.domain.BomiItemUnlockCondition;
import me.bombom.api.v1.bomi.domain.BomiSlot;
import me.bombom.api.v1.bomi.domain.BomiUnlockType;
import me.bombom.api.v1.challenge.domain.Challenge;
import me.bombom.api.v1.challenge.repository.ChallengeParticipantRepository;
import me.bombom.api.v1.challenge.repository.ChallengeRepository;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.repository.MemberRepository;
import me.bombom.api.v1.reading.domain.ContinueReadingRealtime;
import me.bombom.api.v1.reading.repository.ContinueReadingRealtimeRepository;
import me.bombom.support.integration.IntegrationTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * seed 아이템 10(망토)은 공개 특별 아이템이다.
 */
@IntegrationTest
class BomiItemUnlockRepositoryTest {

    private static final long CAPE = 10L;
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 10);

    @Autowired
    private BomiItemUnlockRepository bomiItemUnlockRepository;

    @Autowired
    private BomiItemUnlockConditionRepository bomiItemUnlockConditionRepository;

    @Autowired
    private BomiItemRepository bomiItemRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private ContinueReadingRealtimeRepository continueReadingRealtimeRepository;

    @Autowired
    private ChallengeRepository challengeRepository;

    @Autowired
    private ChallengeParticipantRepository challengeParticipantRepository;

    @Autowired
    private BadgeRepository badgeRepository;

    // bomi_item은 seed라 테스트 정리 대상이 아니다. 테스트에서 넣은 아이템은 직접 지운다.
    private final List<Long> addedItemIds = new ArrayList<>();

    @AfterEach
    void tearDown() {
        bomiItemRepository.deleteAllById(addedItemIds);
        addedItemIds.clear();
    }

    @Test
    void 최고_연속_읽기_일수가_기준_이상인_회원만_돌려준다() {
        Member below = saveMemberWithStreak(29, 29);
        Member equal = saveMemberWithStreak(30, 30);
        Member above = saveMemberWithStreak(31, 31);

        List<Long> memberIds = bomiItemUnlockRepository.findMemberIdsWithMaxStreakAtLeast(
                List.of(below.getId(), equal.getId(), above.getId()), 30);

        assertThat(memberIds).containsExactlyInAnyOrder(equal.getId(), above.getId());
    }

    @Test
    void 지금_연속_읽기가_끊겨도_과거_최고_기록이_기준_이상이면_돌려준다() {
        Member member = saveMemberWithStreak(0, 100);

        List<Long> memberIds = bomiItemUnlockRepository.findMemberIdsWithMaxStreakAtLeast(List.of(member.getId()), 30);

        assertThat(memberIds).containsExactly(member.getId());
    }

    @Test
    void 연속_읽기_조건을_넘어도_요청한_회원이_아니면_돌려주지_않는다() {
        Member requested = saveMemberWithStreak(1, 1);
        saveMemberWithStreak(100, 100);

        List<Long> memberIds = bomiItemUnlockRepository.findMemberIdsWithMaxStreakAtLeast(List.of(requested.getId()), 30);

        assertThat(memberIds).isEmpty();
    }

    @Test
    void 시작된_챌린지_참여_수가_기준_이상인_회원만_돌려준다() {
        Challenge started = saveChallenge(TODAY);
        Challenge startingToday = saveChallenge(TODAY);
        Member once = saveMember();
        Member twice = saveMember();
        participate(started, once);
        participate(started, twice);
        participate(startingToday, twice);

        List<Long> memberIds = bomiItemUnlockRepository.findMemberIdsWithStartedChallengeCountAtLeast(
                List.of(once.getId(), twice.getId()), 2, TODAY);

        assertThat(memberIds).containsExactly(twice.getId());
    }

    @Test
    void 시작_전_챌린지에만_신청한_회원은_참여로_세지_않는다() {
        Challenge notStarted = saveChallenge(TODAY.plusDays(1));
        Member member = saveMember();
        participate(notStarted, member);

        List<Long> memberIds = bomiItemUnlockRepository.findMemberIdsWithStartedChallengeCountAtLeast(
                List.of(member.getId()), 1, TODAY);

        assertThat(memberIds).isEmpty();
    }

    @Test
    void 챌린지_배지_수가_기준_이상인_회원만_돌려주고_연속_읽기_배지는_세지_않는다() {
        Member completedOnce = saveMember();
        Member streakOnly = saveMember();
        badgeRepository.save(challengeBadge(completedOnce, 1L));
        badgeRepository.save(StreakBadge.builder().memberId(streakOnly.getId()).streakDayCount(7).build());

        List<Long> once = bomiItemUnlockRepository.findMemberIdsWithChallengeBadgeCountAtLeast(
                List.of(completedOnce.getId(), streakOnly.getId()), 1);
        List<Long> twice = bomiItemUnlockRepository.findMemberIdsWithChallengeBadgeCountAtLeast(
                List.of(completedOnce.getId(), streakOnly.getId()), 2);

        assertThat(once).containsExactly(completedOnce.getId());
        assertThat(twice).isEmpty();
    }

    @Test
    void 종류별_조건은_공개_아이템의_조건만_돌려준다() {
        BomiItem hidden = addHiddenItem();
        bomiItemUnlockConditionRepository.save(condition(CAPE, BomiUnlockType.STREAK_DAYS));
        bomiItemUnlockConditionRepository.save(condition(hidden.getId(), BomiUnlockType.STREAK_DAYS));

        List<BomiItemUnlockCondition> conditions =
                bomiItemUnlockConditionRepository.findAllOfVisibleItemsByType(BomiUnlockType.STREAK_DAYS);
        List<BomiItemUnlockCondition> otherType =
                bomiItemUnlockConditionRepository.findAllOfVisibleItemsByType(BomiUnlockType.CHALLENGE_JOIN);

        assertThat(conditions).extracting(BomiItemUnlockCondition::getItemId).containsExactly(CAPE);
        assertThat(otherType).isEmpty();
    }

    private Member saveMember() {
        return memberRepository.save(TestFixture.uniqueMemberFixture());
    }

    private Member saveMemberWithStreak(int dayCount, int maxDayCount) {
        Member member = saveMember();
        continueReadingRealtimeRepository.save(ContinueReadingRealtime.builder()
                .memberId(member.getId())
                .dayCount(dayCount)
                .maxDayCount(maxDayCount)
                .build());
        return member;
    }

    private Challenge saveChallenge(LocalDate startDate) {
        return challengeRepository.save(
                TestFixture.createChallenge("챌린지", startDate, startDate.plusDays(20), 21, 1L));
    }

    private void participate(Challenge challenge, Member member) {
        challengeParticipantRepository.save(
                TestFixture.createChallengeParticipant(challenge.getId(), member.getId(), 0));
    }

    private ChallengeBadge challengeBadge(Member member, Long challengeId) {
        return ChallengeBadge.builder()
                .memberId(member.getId())
                .grade(BadgeGrade.BRONZE)
                .challengeId(challengeId)
                .challengeName("챌린지")
                .challengeGeneration(1)
                .build();
    }

    private BomiItemUnlockCondition condition(Long itemId, BomiUnlockType type) {
        return BomiItemUnlockCondition.builder()
                .itemId(itemId)
                .type(type)
                .threshold(1)
                .build();
    }

    private BomiItem addHiddenItem() {
        BomiItem item = bomiItemRepository.save(BomiItem.builder()
                .name("숨긴 망토")
                .slot(BomiSlot.BACK)
                .isBasic(false)
                .isDefault(false)
                .isVisible(false)
                .displayOrder(99)
                .build());
        addedItemIds.add(item.getId());
        return item;
    }
}
