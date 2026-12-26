package me.bombom.api.v1.league.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import me.bombom.api.v1.challenge.domain.notification.NotificationStatus;
import me.bombom.api.v1.league.domain.LeagueDemotionNotification;
import me.bombom.api.v1.league.domain.LeagueGroup;
import me.bombom.api.v1.league.domain.LeagueMember;
import me.bombom.api.v1.league.domain.LeagueTier;
import me.bombom.api.v1.league.domain.LeagueWeek;
import me.bombom.api.v1.league.repository.LeagueDemotionNotificationRepository;
import me.bombom.api.v1.league.repository.LeagueGroupRepository;
import me.bombom.api.v1.league.repository.LeagueMemberRepository;
import me.bombom.api.v1.league.repository.LeagueWeekRepository;
import me.bombom.support.integration.IntegrationTest;
import me.bombom.support.time.MutableClock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@IntegrationTest
class LeagueDemotionNotificationServiceTest {

    private static final ZoneId SEOUL_ZONE = ZoneId.of("Asia/Seoul");
    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 28);
    private static final LocalDateTime SUNDAY_EVENING = MONDAY.plusDays(6).atTime(18, 57);
    private static final long SAFE_MEMBER_ID = 1L;
    private static final long SAVABLE_MEMBER_ID = 2L;

    @Autowired
    private LeagueDemotionNotificationService leagueDemotionNotificationService;

    @Autowired
    private LeagueWeekRepository leagueWeekRepository;

    @Autowired
    private LeagueGroupRepository leagueGroupRepository;

    @Autowired
    private LeagueMemberRepository leagueMemberRepository;

    @Autowired
    private LeagueDemotionNotificationRepository leagueDemotionNotificationRepository;

    @Autowired
    private MutableClock clock;

    @BeforeEach
    void setUp() {
        clock.setInstant(SUNDAY_EVENING.atZone(SEOUL_ZONE).toInstant());
    }

    @Test
    void 오늘_하나만_읽으면_강등을_피하는_회원에게만_한_번_적재한다() {
        LeagueWeek week = leagueWeekRepository.save(LeagueWeek.open(MONDAY.atStartOfDay()));
        LeagueGroup group = leagueGroupRepository.save(LeagueGroup.builder()
                .weekId(week.getId())
                .tier(LeagueTier.GOLD)
                .groupNo(1)
                .build());
        saveMember(week, group, SAFE_MEMBER_ID, 100);
        LeagueMember savable = saveMember(week, group, SAVABLE_MEMBER_ID, 0);
        savable.read(MONDAY.atTime(9, 0), false);
        savable.read(MONDAY.plusDays(2).atTime(9, 0), false);
        leagueMemberRepository.save(savable);

        leagueDemotionNotificationService.createForThisWeekIfAbsent();
        leagueDemotionNotificationService.createForThisWeekIfAbsent();

        assertThat(leagueDemotionNotificationRepository.findAll())
                .extracting(
                        LeagueDemotionNotification::getMemberId,
                        LeagueDemotionNotification::getTier,
                        LeagueDemotionNotification::getStatus
                )
                .containsExactly(tuple(SAVABLE_MEMBER_ID, LeagueTier.GOLD, NotificationStatus.PENDING));
    }

    @Test
    void 이번_주_리그가_열리지_않았으면_적재하지_않는다() {
        leagueWeekRepository.save(LeagueWeek.open(MONDAY.minusWeeks(1).atStartOfDay()));

        leagueDemotionNotificationService.createForThisWeekIfAbsent();

        assertThat(leagueDemotionNotificationRepository.count()).isZero();
    }

    private LeagueMember saveMember(LeagueWeek week, LeagueGroup group, long memberId, int score) {
        return leagueMemberRepository.save(LeagueMember.builder()
                .weekId(week.getId())
                .memberId(memberId)
                .groupId(group.getId())
                .score(score)
                .reachedAt(MONDAY.atStartOfDay())
                .build());
    }
}
