package me.bombom.api.v1.reading.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import java.time.LocalDate;
import java.util.List;
import me.bombom.api.v1.TestFixture;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.repository.MemberRepository;
import me.bombom.api.v1.reading.domain.ContinueReadingRealtime;
import me.bombom.api.v1.reading.domain.DailyReadingRank;
import me.bombom.api.v1.reading.domain.MonthlyReadingRealtime;
import me.bombom.api.v1.reading.domain.ReadingRankingType;
import me.bombom.api.v1.reading.repository.ContinueReadingRealtimeRepository;
import me.bombom.api.v1.reading.repository.DailyReadingRankRepository;
import me.bombom.api.v1.reading.repository.MonthlyReadingRealtimeRepository;
import me.bombom.support.integration.IntegrationTest;
import me.bombom.support.time.MutableClock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@IntegrationTest
class DailyReadingRankServiceTest {

    private static final LocalDate TODAY = LocalDate.now();

    @Autowired
    private DailyReadingRankService dailyReadingRankService;

    @Autowired
    private DailyReadingRankRepository dailyReadingRankRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private MonthlyReadingRealtimeRepository monthlyReadingRealtimeRepository;

    @Autowired
    private ContinueReadingRealtimeRepository continueReadingRealtimeRepository;

    @Autowired
    private MutableClock clock;

    @BeforeEach
    void setUp() {
        clock.setDate(TODAY);
    }

    @Test
    void 하나라도_읽은_회원만_순위를_남기고_같으면_공동_순위로_둔다() {
        Member first = createMember(30, 0);
        Member tied = createMember(30, 7);
        Member third = createMember(10, 9);
        createMember(0, 0);

        dailyReadingRankService.saveTodayRanks();

        assertSoftly(softly -> {
            softly.assertThat(findRanks(ReadingRankingType.MONTHLY))
                    .extracting(DailyReadingRank::getMemberId, DailyReadingRank::getRankOrder)
                    .containsExactlyInAnyOrder(
                            tuple(first.getId(), 1L),
                            tuple(tied.getId(), 1L),
                            tuple(third.getId(), 3L)
                    );
            softly.assertThat(findRanks(ReadingRankingType.CONTINUE))
                    .extracting(DailyReadingRank::getMemberId, DailyReadingRank::getRankOrder)
                    .containsExactlyInAnyOrder(tuple(third.getId(), 1L), tuple(tied.getId(), 2L));
            softly.assertThat(findRanks(ReadingRankingType.ROOKIE))
                    .extracting(DailyReadingRank::getMemberId, DailyReadingRank::getRankOrder)
                    .containsExactlyInAnyOrder(
                            tuple(first.getId(), 1L),
                            tuple(tied.getId(), 1L),
                            tuple(third.getId(), 3L)
                    );
        });
    }

    @Test
    void 자정까지_견줄_어제_순위는_남기고_그보다_오래된_순위는_지운다() {
        createMember(1, 1);
        saveRank(TODAY.minusDays(2));
        saveRank(TODAY.minusDays(1));

        dailyReadingRankService.saveTodayRanks();

        assertThat(dailyReadingRankRepository.findAll())
                .extracting(DailyReadingRank::getRankedDate)
                .containsOnly(TODAY.minusDays(1), TODAY);
    }

    @Test
    void 같은_날_두_번_저장해도_순위가_겹치지_않는다() {
        createMember(1, 1);

        dailyReadingRankService.saveTodayRanks();
        dailyReadingRankService.saveTodayRanks();

        assertThat(dailyReadingRankRepository.count()).isEqualTo(3);
    }

    private Member createMember(int monthlyReadCount, int continueDayCount) {
        Member member = memberRepository.save(TestFixture.uniqueMemberFixture());
        monthlyReadingRealtimeRepository.save(MonthlyReadingRealtime.builder()
                .memberId(member.getId())
                .currentCount(monthlyReadCount)
                .build());
        continueReadingRealtimeRepository.save(ContinueReadingRealtime.builder()
                .memberId(member.getId())
                .dayCount(continueDayCount)
                .build());
        return member;
    }

    private void saveRank(LocalDate rankedDate) {
        dailyReadingRankRepository.save(DailyReadingRank.builder()
                .rankingType(ReadingRankingType.MONTHLY)
                .rankedDate(rankedDate)
                .memberId(1L)
                .rankOrder(1L)
                .build());
    }

    private List<DailyReadingRank> findRanks(ReadingRankingType rankingType) {
        return dailyReadingRankRepository.findAll()
                .stream()
                .filter(rank -> rank.getRankingType() == rankingType)
                .toList();
    }
}
