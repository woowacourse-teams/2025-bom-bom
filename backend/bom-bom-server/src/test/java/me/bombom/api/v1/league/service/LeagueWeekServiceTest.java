package me.bombom.api.v1.league.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import me.bombom.api.v1.TestFixture;
import me.bombom.api.v1.article.domain.ArticleReadHistory;
import me.bombom.api.v1.article.repository.ArticleReadHistoryRepository;
import me.bombom.api.v1.article.repository.ArticleRepository;
import me.bombom.api.v1.league.domain.LeagueGroup;
import me.bombom.api.v1.league.domain.LeagueMember;
import me.bombom.api.v1.league.domain.LeagueResult;
import me.bombom.api.v1.league.domain.LeagueTier;
import me.bombom.api.v1.league.domain.LeagueWeek;
import me.bombom.api.v1.league.domain.MemberLeague;
import me.bombom.api.v1.league.repository.LeagueGroupRepository;
import me.bombom.api.v1.league.repository.LeagueMemberRepository;
import me.bombom.api.v1.league.repository.LeagueWeekRepository;
import me.bombom.api.v1.league.repository.MemberLeagueRepository;
import me.bombom.api.v1.member.enums.Gender;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.repository.MemberRepository;
import me.bombom.api.v1.reading.domain.ContinueReadingRealtime;
import me.bombom.api.v1.reading.repository.ContinueReadingRealtimeRepository;
import me.bombom.support.integration.IntegrationTest;
import me.bombom.support.time.MutableClock;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@IntegrationTest
class LeagueWeekServiceTest {

    private static final ZoneId SEOUL_ZONE = ZoneId.of("Asia/Seoul");
    private static final LocalDate FIRST_MONDAY = LocalDate.of(2026, 12, 28);
    private static final LocalDate SECOND_MONDAY = FIRST_MONDAY.plusWeeks(1);
    private static final LocalDate THIRD_MONDAY = FIRST_MONDAY.plusWeeks(2);
    private static final LocalDateTime FIRST_OPENED_AT = FIRST_MONDAY.atTime(0, 0, 20);
    private static final LocalDateTime SECOND_OPENED_AT = SECOND_MONDAY.atTime(0, 0, 20);
    private static final LocalDateTime THIRD_OPENED_AT = THIRD_MONDAY.atTime(0, 0, 20);
    private static final long STAFF_ROLE_ID = 2L;

    @Autowired
    private LeagueWeekService leagueWeekService;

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
    private ArticleRepository articleRepository;

    @Autowired
    private ArticleReadHistoryRepository articleReadHistoryRepository;

    @Autowired
    private ContinueReadingRealtimeRepository continueReadingRealtimeRepository;

    @Autowired
    private MutableClock clock;

    private long nextArticleId = 1_000L;

    @Test
    void 첫_주는_최근_4주에_읽은_회원을_점수순으로_배치한다() {
        Member streakReader = createMember("streakReader");
        read(streakReader, 1, FIRST_MONDAY.minusDays(1).atTime(9, 0));
        continueReadingRealtimeRepository.save(ContinueReadingRealtime.builder()
                .memberId(streakReader.getId())
                .dayCount(200)
                .build());
        Member manyReader = createMember("manyReader");
        read(manyReader, 28, FIRST_MONDAY.minusDays(1).atTime(9, 0));
        Member oldReader = createMember("oldReader");
        read(oldReader, 5, FIRST_MONDAY.minusWeeks(4).minusDays(1).atTime(9, 0));
        Member staff = memberRepository.save(TestFixture.createMemberWithRole("staff", "staff", STAFF_ROLE_ID));
        read(staff, 5, FIRST_MONDAY.minusDays(1).atTime(9, 0));
        Member loadTester = createMember("loadTester", "loadtest");
        read(loadTester, 5, FIRST_MONDAY.minusDays(1).atTime(9, 0));

        openWeekAt(FIRST_OPENED_AT);

        List<LeagueMember> leagueMembers = findLeagueMembers(FIRST_MONDAY);
        assertSoftly(softly -> {
            softly.assertThat(leagueMembers).extracting(LeagueMember::getMemberId)
                    .containsExactly(streakReader.getId(), manyReader.getId(), staff.getId());
            softly.assertThat(leagueMembers).extracting(LeagueMember::getScore).containsOnly(0);
            softly.assertThat(memberLeagueRepository.findAll()).extracting(MemberLeague::getTier)
                    .containsOnly(LeagueTier.DIAMOND);
        });
    }

    @Test
    void 첫_주에도_지난주까지_이어_온_꾸준함만큼_점수를_받고_시작한다() {
        Member keeper = createMember("keeper");
        for (int weeksAgo = 1; weeksAgo <= 3; weeksAgo++) {
            LocalDate monday = FIRST_MONDAY.minusWeeks(weeksAgo);
            read(keeper, 1, monday.atStartOfDay());
            read(keeper, 1, monday.plusDays(3).atTime(9, 0));
            read(keeper, 1, monday.plusDays(6).atTime(23, 59));
        }
        Member brokenKeeper = createMember("brokenKeeper");
        read(brokenKeeper, 1, FIRST_MONDAY.minusDays(1).atTime(9, 0));
        for (int day = 0; day < 3; day++) {
            read(brokenKeeper, 1, FIRST_MONDAY.minusWeeks(2).plusDays(day).atTime(9, 0));
        }

        openWeekAt(FIRST_OPENED_AT);

        assertSoftly(softly -> {
            softly.assertThat(findLeagueMember(FIRST_MONDAY, keeper).getScore()).isEqualTo(30);
            softly.assertThat(findMemberLeague(keeper).getKeepWeeks()).isEqualTo(3);
            softly.assertThat(findLeagueMember(FIRST_MONDAY, brokenKeeper).getScore()).isZero();
            softly.assertThat(findMemberLeague(brokenKeeper).getKeepWeeks()).isZero();
        });
    }

    @Test
    void 주중에_처음_열면_월요일부터_읽은_기록을_XP로_반영한다() {
        Member placedReader = createMember("placedReader");
        read(placedReader, 1, FIRST_MONDAY.minusDays(1).atTime(9, 0));
        readOnArrivalDay(placedReader, FIRST_MONDAY.atTime(9, 0));
        read(placedReader, 1, FIRST_MONDAY.plusDays(1).atTime(9, 0));
        Member newReader = createMember("newReader");
        read(newReader, 1, FIRST_MONDAY.plusDays(1).atTime(10, 0));
        read(newReader, 1, FIRST_MONDAY.plusDays(2).atTime(15, 0));

        openWeekAt(FIRST_MONDAY.plusDays(2).atTime(15, 0));

        LeagueMember placed = findLeagueMember(FIRST_MONDAY, placedReader);
        LeagueMember joined = findLeagueMember(FIRST_MONDAY, newReader);
        assertSoftly(softly -> {
            softly.assertThat(placed.getScore()).isEqualTo((3 + 10 + 10 + 5) + (3 + 10 + 10));
            softly.assertThat(placed.getReachedAt()).isEqualTo(FIRST_MONDAY.plusDays(1).atTime(9, 0));
            softly.assertThat(findMemberLeague(placedReader).getTier()).isEqualTo(LeagueTier.DIAMOND);
            softly.assertThat(joined.getScore()).isEqualTo(3 + 10 + 10);
            softly.assertThat(findMemberLeague(newReader).getTier()).isEqualTo(LeagueTier.SPROUT);
        });
    }

    @Test
    void 이미_연_주나_시작일보다_앞선_주는_열지_않는다() {
        read(createMember("reader"), 1, FIRST_MONDAY.minusDays(1).atTime(9, 0));

        openWeekAt(LocalDateTime.of(2026, 1, 4, 12, 0));
        long countBeforeStartDate = leagueWeekRepository.count();
        openWeekAt(FIRST_OPENED_AT);
        openWeekAt(FIRST_OPENED_AT.plusDays(3));

        assertSoftly(softly -> {
            softly.assertThat(countBeforeStartDate).isZero();
            softly.assertThat(leagueWeekRepository.count()).isEqualTo(1);
            softly.assertThat(leagueMemberRepository.count()).isEqualTo(1);
        });
    }

    @Test
    void 새_주를_열면_지난주_결과를_확정하고_단계를_옮긴다() {
        List<Member> members = createGoldGroup(20);

        openWeekAt(SECOND_OPENED_AT);

        List<LeagueMember> lastWeekMembers = members.stream()
                .map(member -> findLeagueMember(FIRST_MONDAY, member))
                .toList();
        assertSoftly(softly -> {
            softly.assertThat(lastWeekMembers).extracting(LeagueMember::getFinalRank)
                    .containsExactly(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20);
            softly.assertThat(lastWeekMembers.subList(0, 5)).extracting(LeagueMember::getResult)
                    .containsOnly(LeagueResult.PROMOTED);
            softly.assertThat(lastWeekMembers.subList(5, 15)).extracting(LeagueMember::getResult)
                    .containsOnly(LeagueResult.STAYED);
            softly.assertThat(lastWeekMembers.subList(15, 20)).extracting(LeagueMember::getResult)
                    .containsOnly(LeagueResult.DEMOTED);
            softly.assertThat(findMemberLeague(members.get(4)).getTier()).isEqualTo(LeagueTier.PLATINUM);
            softly.assertThat(findMemberLeague(members.get(5)).getTier()).isEqualTo(LeagueTier.GOLD);
            softly.assertThat(findMemberLeague(members.get(15)).getTier()).isEqualTo(LeagueTier.SILVER);
            softly.assertThat(findWeek(FIRST_MONDAY).getSettledAt()).isEqualTo(SECOND_OPENED_AT);
            softly.assertThat(countMembersByTier(SECOND_MONDAY)).containsExactlyInAnyOrderEntriesOf(Map.of(
                    LeagueTier.PLATINUM, 5L,
                    LeagueTier.GOLD, 10L,
                    LeagueTier.SILVER, 5L
            ));
        });
    }

    @Test
    void 새_주는_꾸준함_보너스로_시작하고_주_3일을_못_채우면_0에서_시작한다() {
        Member keeper = createMember("keeper");
        Member breaker = createMember("breaker");
        Long groupId = createWeekWithGroup(FIRST_MONDAY, LeagueTier.GOLD);
        createParticipant(keeper, groupId, LeagueTier.GOLD, 4, 3);
        createParticipant(breaker, groupId, LeagueTier.GOLD, 4, 2);

        openWeekAt(SECOND_OPENED_AT);

        assertSoftly(softly -> {
            softly.assertThat(findLeagueMember(SECOND_MONDAY, keeper).getScore()).isEqualTo(50);
            softly.assertThat(findMemberLeague(keeper).getKeepWeeks()).isEqualTo(5);
            softly.assertThat(findLeagueMember(SECOND_MONDAY, breaker).getScore()).isZero();
            softly.assertThat(findMemberLeague(breaker).getKeepWeeks()).isZero();
        });
    }

    @Test
    void 두_주_연속_읽지_않으면_리그에서_빠지고_지난주_결과도_보여_주지_않는다() {
        Member idleMember = createMember("idleMember");
        Member reader = createMember("reader");
        Long groupId = createWeekWithGroup(FIRST_MONDAY, LeagueTier.GOLD);
        createParticipant(idleMember, groupId, LeagueTier.GOLD, 0, 0);
        createParticipant(reader, groupId, LeagueTier.GOLD, 0, 1);

        openWeekAt(SECOND_OPENED_AT);
        boolean participatesInSecondWeek = leagueMemberRepository.existsByWeekIdAndMemberId(
                findWeek(SECOND_MONDAY).getId(),
                idleMember.getId()
        );
        openWeekAt(THIRD_OPENED_AT);

        assertSoftly(softly -> {
            softly.assertThat(participatesInSecondWeek).isTrue();
            softly.assertThat(memberLeagueRepository.findByMemberId(idleMember.getId())).isEmpty();
            softly.assertThat(leagueMemberRepository.existsByWeekIdAndMemberId(
                    findWeek(THIRD_MONDAY).getId(),
                    idleMember.getId()
            )).isFalse();
            softly.assertThat(findLeagueMember(SECOND_MONDAY, idleMember).hasUncheckedResult()).isFalse();
        });
    }

    @Test
    void 한_단계가_스무_명을_넘으면_지난주_XP순으로_지그재그_편성한다() {
        List<Member> members = createSproutGroups(50);

        openWeekAt(SECOND_OPENED_AT);

        Map<Long, LeagueGroup> silverGroups = findGroups(SECOND_MONDAY, LeagueTier.SILVER);
        Map<Long, LeagueGroup> sproutGroups = findGroups(SECOND_MONDAY, LeagueTier.SPROUT);
        List<Integer> sproutGroupNos = members.stream()
                .map(member -> findLeagueMember(SECOND_MONDAY, member))
                .filter(leagueMember -> sproutGroups.containsKey(leagueMember.getGroupId()))
                .map(leagueMember -> sproutGroups.get(leagueMember.getGroupId()).getGroupNo())
                .toList();
        assertSoftly(softly -> {
            softly.assertThat(silverGroups).hasSize(1);
            softly.assertThat(sproutGroups).hasSize(2);
            softly.assertThat(sproutGroupNos.subList(0, 8)).containsExactly(1, 2, 2, 1, 1, 2, 2, 1);
            softly.assertThat(sproutGroupNos).hasSize(38);
            softly.assertThat(sproutGroupNos.stream().filter(groupNo -> groupNo == 1)).hasSize(19);
        });
    }

    private void openWeekAt(LocalDateTime now) {
        clock.setInstant(now.atZone(SEOUL_ZONE).toInstant());
        leagueWeekService.openThisWeekIfAbsent();
    }

    /**
     * 1위부터 20위까지 XP가 모두 다른 골드 조. 모두 하루씩 읽었다.
     */
    private List<Member> createGoldGroup(int memberCount) {
        Long groupId = createWeekWithGroup(FIRST_MONDAY, LeagueTier.GOLD);
        List<Member> members = new ArrayList<>();
        for (int order = 0; order < memberCount; order++) {
            Member member = createMember("gold" + order);
            createParticipant(member, groupId, LeagueTier.GOLD, 0, 1, (memberCount - order) * 10);
            members.add(member);
        }
        return members;
    }

    /**
     * 20명, 20명, 10명으로 나뉜 새싹 세 조. 앞에 만든 회원일수록 XP가 높다.
     */
    private List<Member> createSproutGroups(int memberCount) {
        LeagueWeek week = createWeek(FIRST_MONDAY);
        List<Member> members = new ArrayList<>();
        Long groupId = null;
        for (int order = 0; order < memberCount; order++) {
            if (order % LeagueGroup.CAPACITY == 0) {
                groupId = createGroup(week, LeagueTier.SPROUT, order / LeagueGroup.CAPACITY + 1);
            }
            Member member = createMember("sprout" + order);
            createParticipant(member, groupId, LeagueTier.SPROUT, 0, 1, (memberCount - order) * 10);
            members.add(member);
        }
        return members;
    }

    private Long createWeekWithGroup(LocalDate monday, LeagueTier tier) {
        return createGroup(createWeek(monday), tier, 1);
    }

    private LeagueWeek createWeek(LocalDate monday) {
        return leagueWeekRepository.save(LeagueWeek.open(monday.atTime(0, 0, 20)));
    }

    private Long createGroup(LeagueWeek week, LeagueTier tier, int groupNo) {
        return leagueGroupRepository.save(LeagueGroup.builder()
                .weekId(week.getId())
                .tier(tier)
                .groupNo(groupNo)
                .build()).getId();
    }

    private void createParticipant(Member member, Long groupId, LeagueTier tier, int keepWeeks, int readDays) {
        createParticipant(member, groupId, tier, keepWeeks, readDays, 0);
    }

    private void createParticipant(
            Member member,
            Long groupId,
            LeagueTier tier,
            int keepWeeks,
            int readDays,
            int startScore
    ) {
        memberLeagueRepository.save(MemberLeague.builder()
                .memberId(member.getId())
                .tier(tier)
                .keepWeeks(keepWeeks)
                .build());
        LeagueMember leagueMember = LeagueMember.builder()
                .weekId(findWeek(FIRST_MONDAY).getId())
                .memberId(member.getId())
                .groupId(groupId)
                .score(startScore)
                .reachedAt(FIRST_MONDAY.atStartOfDay())
                .build();
        for (int day = 0; day < readDays; day++) {
            leagueMember.read(FIRST_MONDAY.plusDays(day).atTime(9, 0), true);
        }
        leagueMemberRepository.save(leagueMember);
    }

    private Member createMember(String nickname) {
        return createMember(nickname, "google");
    }

    private Member createMember(String nickname, String provider) {
        return memberRepository.save(Member.builder()
                .provider(provider)
                .providerId(nickname)
                .email(nickname + "@bombom.news")
                .nickname(nickname)
                .gender(Gender.NONE)
                .roleId(1L)
                .build());
    }

    private void read(Member member, int count, LocalDateTime readAt) {
        for (int index = 0; index < count; index++) {
            saveReadHistory(member, nextArticleId++, readAt.plusSeconds(index));
        }
    }

    private void readOnArrivalDay(Member member, LocalDateTime readAt) {
        Long articleId = articleRepository.save(TestFixture.createArticle("도착한 글", member.getId(), 1L, readAt.minusHours(1)))
                .getId();
        saveReadHistory(member, articleId, readAt);
    }

    private void saveReadHistory(Member member, Long articleId, LocalDateTime readAt) {
        articleReadHistoryRepository.save(ArticleReadHistory.builder()
                .memberId(member.getId())
                .articleId(articleId)
                .newsletterId(1L)
                .categoryId(1L)
                .readAt(readAt)
                .build());
    }

    private LeagueWeek findWeek(LocalDate monday) {
        return leagueWeekRepository.findByStartDate(monday).orElseThrow();
    }

    private List<LeagueMember> findLeagueMembers(LocalDate monday) {
        return leagueMemberRepository.findAllByWeekId(findWeek(monday).getId());
    }

    private LeagueMember findLeagueMember(LocalDate monday, Member member) {
        return leagueMemberRepository.findByWeekIdAndMemberId(findWeek(monday).getId(), member.getId()).orElseThrow();
    }

    private MemberLeague findMemberLeague(Member member) {
        return memberLeagueRepository.findByMemberId(member.getId()).orElseThrow();
    }

    private Map<Long, LeagueGroup> findGroups(LocalDate monday, LeagueTier tier) {
        return leagueGroupRepository.findAllByWeekId(findWeek(monday).getId())
                .stream()
                .filter(group -> group.getTier() == tier)
                .collect(Collectors.toMap(LeagueGroup::getId, Function.identity()));
    }

    private Map<LeagueTier, Long> countMembersByTier(LocalDate monday) {
        Map<Long, LeagueTier> tiersByGroupId = leagueGroupRepository.findAllByWeekId(findWeek(monday).getId())
                .stream()
                .collect(Collectors.toMap(LeagueGroup::getId, LeagueGroup::getTier));
        return findLeagueMembers(monday).stream()
                .collect(Collectors.groupingBy(
                        leagueMember -> tiersByGroupId.get(leagueMember.getGroupId()),
                        Collectors.counting()
                ));
    }
}
