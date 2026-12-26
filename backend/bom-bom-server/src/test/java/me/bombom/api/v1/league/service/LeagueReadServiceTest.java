package me.bombom.api.v1.league.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import me.bombom.api.v1.TestFixture;
import me.bombom.api.v1.league.domain.LeagueGroup;
import me.bombom.api.v1.league.domain.LeagueMember;
import me.bombom.api.v1.league.domain.LeagueTier;
import me.bombom.api.v1.league.domain.LeagueWeek;
import me.bombom.api.v1.league.domain.MemberLeague;
import me.bombom.api.v1.league.dto.LeagueGroupSize;
import me.bombom.api.v1.league.repository.LeagueGroupRepository;
import me.bombom.api.v1.league.repository.LeagueMemberRepository;
import me.bombom.api.v1.league.repository.LeagueWeekRepository;
import me.bombom.api.v1.league.repository.MemberLeagueRepository;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.enums.Gender;
import me.bombom.api.v1.member.repository.MemberRepository;
import me.bombom.support.integration.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.support.TransactionTemplate;

@IntegrationTest
class LeagueReadServiceTest {

    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 28);
    private static final LocalDateTime OPENED_AT = MONDAY.atTime(0, 0, 20);
    private static final LocalDateTime READ_AT = MONDAY.atTime(9, 0);
    private static final long STAFF_ROLE_ID = 2L;

    @Autowired
    private LeagueReadService leagueReadService;

    @Autowired
    private LeagueXpService leagueXpService;

    @Autowired
    private LeagueWeekRepository leagueWeekRepository;

    @Autowired
    private LeagueGroupRepository leagueGroupRepository;

    @Autowired
    private LeagueMemberRepository leagueMemberRepository;

    @Autowired
    private MemberLeagueRepository memberLeagueRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private LeagueWeek week;

    @BeforeEach
    void setUp() {
        week = leagueWeekRepository.save(LeagueWeek.open(OPENED_AT));
    }

    @Test
    void 처음_읽은_회원은_새싹_1조에_들어가고_바로_XP를_받는다() {
        Member member = createMember();

        leagueReadService.recordRead(member.getId(), READ_AT, true);

        LeagueMember leagueMember = findLeagueMember(member);
        LeagueGroup group = leagueGroupRepository.findById(leagueMember.getGroupId()).orElseThrow();
        assertSoftly(softly -> {
            softly.assertThat(group.getTier()).isEqualTo(LeagueTier.SPROUT);
            softly.assertThat(group.getGroupNo()).isEqualTo(1);
            softly.assertThat(leagueMember.getScore()).isEqualTo(3 + 10 + 10 + 5);
            softly.assertThat(memberLeagueRepository.findByMemberId(member.getId())).isPresent();
        });
    }

    @Test
    void 새싹_조에_빈자리가_없으면_새_조를_만든다() {
        fillSproutGroup(LeagueGroup.CAPACITY);
        Member member = createMember();

        leagueReadService.recordRead(member.getId(), READ_AT, true);

        LeagueGroup group = leagueGroupRepository.findById(findLeagueMember(member).getGroupId()).orElseThrow();
        assertThat(group.getGroupNo()).isEqualTo(2);
    }

    @Test
    void 동시에_참여해도_한_조가_스무_명을_넘지_않는다() throws Exception {
        fillSproutGroup(LeagueGroup.CAPACITY - 1);
        List<Member> newMembers = new ArrayList<>();
        for (int index = 0; index < 6; index++) {
            newMembers.add(createMember());
        }

        runConcurrently(newMembers.stream()
                .<Runnable>map(member -> () -> leagueReadService.recordRead(member.getId(), READ_AT, true))
                .toList());

        assertThat(leagueGroupRepository.findGroupSizes(week.getId()))
                .extracting(LeagueGroupSize::groupNo, LeagueGroupSize::memberCount)
                .containsExactlyInAnyOrder(
                        tuple(1, 20L),
                        tuple(2, 5L)
                );
    }

    @Test
    void 같은_회원의_읽기가_동시에_들어와도_한_번만_참여하고_하루_상한을_지킨다() throws Exception {
        Member member = createMember();
        List<Runnable> reads = new ArrayList<>();
        for (int index = 0; index < 6; index++) {
            LocalDateTime readAt = READ_AT.plusMinutes(index);
            reads.add(() -> leagueReadService.recordRead(member.getId(), readAt, true));
        }

        runConcurrently(reads);

        LeagueMember leagueMember = findLeagueMember(member);
        assertSoftly(softly -> {
            softly.assertThat(leagueMember.getScore()).isEqualTo(58);
            softly.assertThat(leagueMember.getReadCount()).isEqualTo(6);
            softly.assertThat(leagueMemberRepository.count()).isEqualTo(1);
        });
    }

    @Test
    void 운영진도_읽으면_참여한다() {
        Member staff = memberRepository.save(TestFixture.createMemberWithRole("staff", "staff", STAFF_ROLE_ID));

        leagueReadService.recordRead(staff.getId(), READ_AT, true);

        assertThat(findLeagueMember(staff).getScore()).isEqualTo(3 + 10 + 10 + 5);
    }

    @Test
    void 부하_테스트_계정은_읽어도_참여하지_않는다() {
        Member loadTester = memberRepository.save(Member.builder()
                .provider(Member.LOAD_TEST_PROVIDER)
                .providerId("loadTester")
                .email("loadTester@bombom.news")
                .nickname("loadTester")
                .gender(Gender.NONE)
                .roleId(1L)
                .build());

        leagueReadService.recordRead(loadTester.getId(), READ_AT, true);

        assertThat(leagueMemberRepository.count()).isZero();
    }

    @Test
    void 편성_전이나_마감한_주의_읽기는_XP를_주지_않는다() {
        Member member = createMember();

        leagueReadService.recordRead(member.getId(), OPENED_AT.minusSeconds(1), true);
        leagueReadService.recordRead(member.getId(), OPENED_AT.minusWeeks(1), true);
        week.settle(MONDAY.plusWeeks(1).atTime(0, 0, 20));
        leagueWeekRepository.save(week);
        leagueReadService.recordRead(member.getId(), READ_AT, true);

        assertThat(leagueMemberRepository.count()).isZero();
    }

    @Test
    void 새_주를_여는_중에_읽으면_다_열릴_때까지_기다렸다가_XP를_받는다() throws Exception {
        Member member = createMember();
        LocalDateTime openedAt = OPENED_AT.plusWeeks(1);

        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            Future<?> read = transactionTemplate.execute(status -> {
                week = leagueWeekRepository.save(LeagueWeek.open(openedAt));
                Future<?> submitted = executor.submit(
                        () -> leagueReadService.recordRead(member.getId(), openedAt.plusSeconds(1), true)
                );
                assertThatThrownBy(() -> submitted.get(500, TimeUnit.MILLISECONDS))
                        .isInstanceOf(TimeoutException.class);
                return submitted;
            });
            read.get();
        }

        assertThat(findLeagueMember(member).getScore()).isEqualTo(3 + 10 + 10 + 5);
    }

    @Test
    void 접속_XP는_하루_한_번만_받고_다음_날_다시_받는다() {
        Member member = createMember();
        leagueReadService.recordRead(member.getId(), READ_AT, false);
        int scoreAfterRead = findLeagueMember(member).getScore();

        leagueXpService.addVisitXp(member.getId(), READ_AT.plusHours(1));
        int scoreAfterSameDayVisit = findLeagueMember(member).getScore();
        leagueXpService.addVisitXp(member.getId(), READ_AT.plusDays(1));
        leagueXpService.addVisitXp(member.getId(), READ_AT.plusDays(1).plusHours(1));

        LeagueMember leagueMember = findLeagueMember(member);
        assertSoftly(softly -> {
            softly.assertThat(scoreAfterRead).isEqualTo(23);
            softly.assertThat(scoreAfterSameDayVisit).isEqualTo(23);
            softly.assertThat(leagueMember.getScore()).isEqualTo(26);
            softly.assertThat(leagueMember.getReachedAt()).isEqualTo(READ_AT.plusDays(1));
        });
    }

    @Test
    void 접속만으로는_리그에_들어가지_않는다() {
        Member member = createMember();

        boolean recorded = leagueXpService.addVisitXp(member.getId(), READ_AT);

        assertSoftly(softly -> {
            softly.assertThat(recorded).isTrue();
            softly.assertThat(leagueMemberRepository.count()).isZero();
        });
    }

    @Test
    void 이번_주를_아직_열지_않았으면_접속을_다음_요청에서_다시_시도한다() {
        Member member = createMember();

        boolean recorded = leagueXpService.addVisitXp(member.getId(), READ_AT.plusWeeks(1));

        assertThat(recorded).isFalse();
    }

    private void fillSproutGroup(int memberCount) {
        Long groupId = leagueGroupRepository.save(LeagueGroup.builder()
                .weekId(week.getId())
                .tier(LeagueTier.SPROUT)
                .groupNo(LeagueGroup.FIRST_GROUP_NO)
                .build()).getId();
        for (int index = 0; index < memberCount; index++) {
            Member member = createMember();
            memberLeagueRepository.save(MemberLeague.join(member.getId()));
            leagueMemberRepository.save(LeagueMember.builder()
                    .weekId(week.getId())
                    .memberId(member.getId())
                    .groupId(groupId)
                    .reachedAt(OPENED_AT)
                    .build());
        }
    }

    private Member createMember() {
        return memberRepository.save(TestFixture.uniqueMemberFixture());
    }

    private LeagueMember findLeagueMember(Member member) {
        return leagueMemberRepository.findByWeekIdAndMemberId(week.getId(), member.getId()).orElseThrow();
    }

    private void runConcurrently(List<Runnable> tasks) throws Exception {
        CountDownLatch startSignal = new CountDownLatch(1);
        try (ExecutorService executor = Executors.newFixedThreadPool(tasks.size())) {
            List<Future<?>> futures = new ArrayList<>();
            for (Runnable task : tasks) {
                futures.add(executor.submit(() -> {
                    startSignal.await();
                    task.run();
                    return null;
                }));
            }
            startSignal.countDown();
            for (Future<?> future : futures) {
                future.get();
            }
        }
    }
}
