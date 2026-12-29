package me.bombom.api.v1.bomi.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.assertj.core.groups.Tuple.tuple;

import java.util.List;
import me.bombom.api.v1.TestFixture;
import me.bombom.api.v1.bomi.domain.BomiItemOwnership;
import me.bombom.api.v1.bomi.domain.BomiItemUnlock;
import me.bombom.api.v1.bomi.domain.BomiItemUnlockCondition;
import me.bombom.api.v1.bomi.domain.BomiUnlockType;
import me.bombom.api.v1.bomi.repository.BomiItemOwnershipRepository;
import me.bombom.api.v1.bomi.repository.BomiItemUnlockConditionRepository;
import me.bombom.api.v1.bomi.repository.BomiItemUnlockRepository;
import me.bombom.api.v1.bomi.service.unlock.BomiUnlockJudge;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.repository.MemberRepository;
import me.bombom.api.v1.reading.domain.ContinueReadingRealtime;
import me.bombom.api.v1.reading.repository.ContinueReadingRealtimeRepository;
import me.bombom.support.integration.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * seed 아이템 9(메달), 10(망토)은 공개 특별 아이템이다.
 */
@IntegrationTest
class BomiUnlockServiceTest {

    private static final long MEDAL = 9L;
    private static final long CAPE = 10L;

    @Autowired
    private BomiUnlockService bomiUnlockService;

    @Autowired
    private BomiItemUnlockConditionRepository bomiItemUnlockConditionRepository;

    @Autowired
    private BomiItemUnlockRepository bomiItemUnlockRepository;

    @Autowired
    private BomiItemOwnershipRepository bomiItemOwnershipRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private ContinueReadingRealtimeRepository continueReadingRealtimeRepository;

    @Autowired
    private List<BomiUnlockJudge> bomiUnlockJudges;

    @Test
    void 조건을_달성한_회원에게_해금_기록과_새_아이템으로_보유를_만든다() {
        saveCondition(CAPE, BomiUnlockType.STREAK_DAYS, 30);
        Member member = saveMemberWithMaxStreak(30);

        bomiUnlockService.unlock(BomiUnlockType.STREAK_DAYS, List.of(member.getId()));

        List<BomiItemOwnership> owned = bomiItemOwnershipRepository.findAllByMemberId(member.getId());
        assertSoftly(softly -> {
            softly.assertThat(bomiItemUnlockRepository.findAll())
                    .extracting(BomiItemUnlock::getMemberId, BomiItemUnlock::getItemId)
                    .containsExactly(tuple(member.getId(), CAPE));
            softly.assertThat(owned).extracting(BomiItemOwnership::getItemId).containsExactly(CAPE);
            softly.assertThat(owned).extracting(BomiItemOwnership::getAcknowledgedAt).containsOnlyNulls();
        });
    }

    @Test
    void 조건에_못_미친_회원에게는_아무것도_만들지_않는다() {
        saveCondition(CAPE, BomiUnlockType.STREAK_DAYS, 30);
        Member member = saveMemberWithMaxStreak(29);

        bomiUnlockService.unlock(BomiUnlockType.STREAK_DAYS, List.of(member.getId()));

        assertSoftly(softly -> {
            softly.assertThat(bomiItemUnlockRepository.findAll()).isEmpty();
            softly.assertThat(bomiItemOwnershipRepository.findAllByMemberId(member.getId())).isEmpty();
        });
    }

    @Test
    void 같은_회원을_두_번_처리해도_한_번만_지급한다() {
        saveCondition(CAPE, BomiUnlockType.STREAK_DAYS, 30);
        Member member = saveMemberWithMaxStreak(30);

        bomiUnlockService.unlock(BomiUnlockType.STREAK_DAYS, List.of(member.getId()));
        bomiUnlockService.unlock(BomiUnlockType.STREAK_DAYS, List.of(member.getId()));

        assertSoftly(softly -> {
            softly.assertThat(bomiItemUnlockRepository.findAll()).hasSize(1);
            softly.assertThat(bomiItemOwnershipRepository.findAllByMemberId(member.getId())).hasSize(1);
        });
    }

    @Test
    void 이미_보유한_아이템이면_보유를_새_아이템으로_되돌리지_않는다() {
        saveCondition(CAPE, BomiUnlockType.STREAK_DAYS, 30);
        Member member = saveMemberWithMaxStreak(30);
        bomiItemOwnershipRepository.save(BomiItemOwnership.builder().memberId(member.getId()).itemId(CAPE).build());

        bomiUnlockService.unlock(BomiUnlockType.STREAK_DAYS, List.of(member.getId()));

        assertThat(bomiItemOwnershipRepository.findAllByMemberId(member.getId())).hasSize(1);
    }

    @Test
    void 다른_종류의_조건이_붙은_아이템은_지급하지_않는다() {
        saveCondition(CAPE, BomiUnlockType.STREAK_DAYS, 1);
        saveCondition(MEDAL, BomiUnlockType.CHALLENGE_COMPLETE, 1);
        Member member = saveMemberWithMaxStreak(1);

        bomiUnlockService.unlock(BomiUnlockType.STREAK_DAYS, List.of(member.getId()));

        assertThat(bomiItemOwnershipRepository.findAllByMemberId(member.getId()))
                .extracting(BomiItemOwnership::getItemId)
                .containsExactly(CAPE);
    }

    @Test
    void 여러_회원_중_조건을_달성한_회원에게만_지급한다() {
        saveCondition(CAPE, BomiUnlockType.STREAK_DAYS, 30);
        Member achieved = saveMemberWithMaxStreak(30);
        Member notAchieved = saveMemberWithMaxStreak(10);

        bomiUnlockService.unlock(BomiUnlockType.STREAK_DAYS, List.of(achieved.getId(), notAchieved.getId()));

        assertSoftly(softly -> {
            softly.assertThat(bomiItemOwnershipRepository.findAllByMemberId(achieved.getId())).hasSize(1);
            softly.assertThat(bomiItemOwnershipRepository.findAllByMemberId(notAchieved.getId())).isEmpty();
        });
    }

    @Test
    void 탈퇴해_없는_회원_id가_섞여도_있는_회원에게만_지급한다() {
        saveCondition(CAPE, BomiUnlockType.STREAK_DAYS, 1);
        Member member = saveMemberWithMaxStreak(1);
        continueReadingRealtimeRepository.save(ContinueReadingRealtime.builder()
                .memberId(Long.MAX_VALUE)
                .dayCount(0)
                .maxDayCount(1)
                .build());

        bomiUnlockService.unlock(BomiUnlockType.STREAK_DAYS, List.of(member.getId(), Long.MAX_VALUE));

        assertSoftly(softly -> {
            softly.assertThat(bomiItemUnlockRepository.findAll())
                    .extracting(BomiItemUnlock::getMemberId)
                    .containsExactly(member.getId());
            softly.assertThat(bomiItemOwnershipRepository.findAllByMemberId(Long.MAX_VALUE)).isEmpty();
        });
    }

    @Test
    void 회원_목록이_비어_있으면_아무것도_하지_않는다() {
        saveCondition(CAPE, BomiUnlockType.STREAK_DAYS, 1);

        bomiUnlockService.unlock(BomiUnlockType.STREAK_DAYS, List.of());

        assertThat(bomiItemUnlockRepository.findAll()).isEmpty();
    }

    @Test
    void 모든_해금_조건_종류에_판단기가_있다() {
        assertThat(bomiUnlockJudges)
                .extracting(BomiUnlockJudge::type)
                .containsExactlyInAnyOrder(BomiUnlockType.values());
    }

    private void saveCondition(Long itemId, BomiUnlockType type, int threshold) {
        bomiItemUnlockConditionRepository.save(BomiItemUnlockCondition.builder()
                .itemId(itemId)
                .type(type)
                .threshold(threshold)
                .build());
    }

    private Member saveMemberWithMaxStreak(int maxDayCount) {
        Member member = memberRepository.save(TestFixture.uniqueMemberFixture());
        continueReadingRealtimeRepository.save(ContinueReadingRealtime.builder()
                .memberId(member.getId())
                .dayCount(0)
                .maxDayCount(maxDayCount)
                .build());
        return member;
    }
}
