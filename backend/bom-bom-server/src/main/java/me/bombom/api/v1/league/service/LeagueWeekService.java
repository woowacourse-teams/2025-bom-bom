package me.bombom.api.v1.league.service;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.bombom.api.v1.article.repository.ArticleReadHistoryRepository;
import me.bombom.api.v1.league.config.LeagueProperties;
import me.bombom.api.v1.league.domain.LeagueEligibility;
import me.bombom.api.v1.league.domain.LeagueEntrant;
import me.bombom.api.v1.league.domain.LeagueGroup;
import me.bombom.api.v1.league.domain.LeagueGrouping;
import me.bombom.api.v1.league.domain.LeagueMember;
import me.bombom.api.v1.league.domain.LeagueTier;
import me.bombom.api.v1.league.domain.LeagueWeek;
import me.bombom.api.v1.league.dto.LeagueRead;
import me.bombom.api.v1.league.repository.LeagueGroupRepository;
import me.bombom.api.v1.league.repository.LeagueMemberRepository;
import me.bombom.api.v1.league.repository.LeagueWeekRepository;
import me.bombom.api.v1.member.domain.Member;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 이번 주 리그를 연다. 지난주 마감과 새 조 편성을 한 트랜잭션으로 처리해 중간 상태가 보이지 않는다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LeagueWeekService {

    private final LeaguePlacementService leaguePlacementService;
    private final LeagueSettlementService leagueSettlementService;
    private final LeagueJoinService leagueJoinService;
    private final LeagueWeekRepository leagueWeekRepository;
    private final LeagueGroupRepository leagueGroupRepository;
    private final LeagueMemberRepository leagueMemberRepository;
    private final ArticleReadHistoryRepository articleReadHistoryRepository;
    private final LeagueProperties leagueProperties;
    private final Clock clock;

    @Transactional
    public void openThisWeekIfAbsent() {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDate startDate = LeagueWeek.startDateOf(now.toLocalDate());
        if (startDate.isBefore(leagueProperties.startDate()) || leagueWeekRepository.existsByStartDate(startDate)) {
            return;
        }

        List<LeagueEntrant> entrants = leagueWeekRepository.findTopByOrderByStartDateDesc()
                .map(lastWeek -> leagueSettlementService.settle(lastWeek, now))
                .orElseGet(() -> leaguePlacementService.placeFirstWeek(startDate));
        LeagueWeek week = leagueWeekRepository.save(LeagueWeek.open(now));
        List<LeagueMember> leagueMembers = assignGroups(week, entrants);
        applyEarlyReads(week, leagueMembers);
        log.info("리그 주 열기 완료 - startDate={}, members={}", startDate, leagueMembers.size());
    }

    private List<LeagueMember> assignGroups(LeagueWeek week, List<LeagueEntrant> entrants) {
        Map<LeagueTier, List<LeagueEntrant>> entrantsByTier = entrants.stream()
                .collect(groupingBy(LeagueEntrant::tier, () -> new EnumMap<>(LeagueTier.class), toList()));
        List<LeagueMember> leagueMembers = new ArrayList<>();
        entrantsByTier.forEach((tier, tierEntrants) -> {
            List<List<LeagueEntrant>> groups = LeagueGrouping.group(tierEntrants, LeagueGroup.CAPACITY);
            for (int index = 0; index < groups.size(); index++) {
                Long groupId = createGroup(week.getId(), tier, LeagueGroup.FIRST_GROUP_NO + index);
                groups.get(index)
                        .stream()
                        .map(entrant -> createLeagueMember(week, groupId, entrant))
                        .forEach(leagueMembers::add);
            }
        });
        return leagueMemberRepository.saveAll(leagueMembers);
    }

    private Long createGroup(
            Long weekId,
            LeagueTier tier,
            int groupNo
    ) {
        return leagueGroupRepository.save(LeagueGroup.builder()
                        .weekId(weekId)
                        .tier(tier)
                        .groupNo(groupNo)
                        .build())
                .getId();
    }

    private LeagueMember createLeagueMember(
            LeagueWeek week,
            Long groupId,
            LeagueEntrant entrant
    ) {
        return LeagueMember.builder()
                .weekId(week.getId())
                .memberId(entrant.memberId())
                .groupId(groupId)
                .score(entrant.startScore())
                .reachedAt(week.getStartDate().atStartOfDay())
                .build();
    }

    /**
     * 월요일 0시부터 조를 편성한 순간까지의 읽기를 반영한다. 보통 몇 초 분량이고, 주중에 처음 열면 며칠 치다.
     */
    private void applyEarlyReads(LeagueWeek week, List<LeagueMember> leagueMembers) {
        List<LeagueRead> earlyReads = articleReadHistoryRepository.findLeagueReads(
                week.getStartDate().atStartOfDay(),
                week.getOpenedAt(),
                LeagueEligibility.MEMBER_ROLE_ID,
                Member.LOAD_TEST_PROVIDER
        );
        Map<Long, LeagueMember> leagueMembersByMemberId = leagueMembers.stream()
                .collect(toMap(LeagueMember::getMemberId, Function.identity()));
        for (LeagueRead earlyRead : earlyReads) {
            leagueMembersByMemberId.computeIfAbsent(
                            earlyRead.memberId(),
                            memberId -> leagueJoinService.join(week, memberId, earlyRead.readAt())
                    )
                    .read(earlyRead.readAt(), earlyRead.isArrivalDay());
        }
    }
}
