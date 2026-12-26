package me.bombom.api.v1.league.service;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.toSet;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.bombom.api.v1.article.repository.ArticleReadHistoryRepository;
import me.bombom.api.v1.league.domain.LeagueEligibility;
import me.bombom.api.v1.league.domain.LeagueEntrant;
import me.bombom.api.v1.league.domain.LeaguePlacement;
import me.bombom.api.v1.league.domain.LeagueTier;
import me.bombom.api.v1.league.domain.LeagueXp;
import me.bombom.api.v1.league.domain.MemberLeague;
import me.bombom.api.v1.league.dto.LeagueKeptWeek;
import me.bombom.api.v1.league.dto.LeaguePlacementCandidate;
import me.bombom.api.v1.league.repository.MemberLeagueRepository;
import me.bombom.api.v1.member.domain.Member;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 리그를 처음 여는 주에 한 번만 하는 배치. 최근 4주에 하나라도 읽은 회원을 여덟 단계로 나눈다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LeaguePlacementService {

    private static final int PLACEMENT_WEEKS = 4;

    private final ArticleReadHistoryRepository articleReadHistoryRepository;
    private final MemberLeagueRepository memberLeagueRepository;

    /**
     * @return 단계마다 배치 점수가 높은 순으로 늘어놓은 회원
     */
    @Transactional
    public List<LeagueEntrant> placeFirstWeek(LocalDate weekStartDate) {
        List<LeaguePlacementCandidate> candidates = findCandidates(weekStartDate);
        List<LeagueTier> tiers = LeaguePlacement.place(candidates.size());
        Map<Long, Set<Long>> keptWeeksByMemberId = findKeptWeeks(weekStartDate);

        List<MemberLeague> memberLeagues = new ArrayList<>();
        for (int order = 0; order < candidates.size(); order++) {
            Long memberId = candidates.get(order).memberId();
            memberLeagues.add(MemberLeague.builder()
                    .memberId(memberId)
                    .tier(tiers.get(order))
                    .keepWeeks(countKeepWeeks(keptWeeksByMemberId.getOrDefault(memberId, Set.of())))
                    .build());
        }
        log.info("리그 첫 배치 완료 - weekStartDate={}, members={}", weekStartDate, memberLeagues.size());
        return memberLeagueRepository.saveAll(memberLeagues)
                .stream()
                .map(LeagueEntrant::from)
                .toList();
    }

    private List<LeaguePlacementCandidate> findCandidates(LocalDate weekStartDate) {
        return articleReadHistoryRepository.findLeaguePlacementCandidates(
                        weekStartDate.minusWeeks(PLACEMENT_WEEKS).atStartOfDay(),
                        weekStartDate.atStartOfDay(),
                        LeagueEligibility.MEMBER_ROLE_ID,
                        Member.LOAD_TEST_PROVIDER
                )
                .stream()
                .sorted(LeaguePlacementCandidate.STRONGEST_FIRST)
                .toList();
    }

    private Map<Long, Set<Long>> findKeptWeeks(LocalDate weekStartDate) {
        return articleReadHistoryRepository.findLeagueKeptWeeksBefore(weekStartDate, LeagueXp.KEEP_READ_DAYS)
                .stream()
                .collect(groupingBy(LeagueKeptWeek::memberId, mapping(LeagueKeptWeek::weeksAgo, toSet())));
    }

    /**
     * 바로 지난주부터 거슬러 올라가며 주 3일을 채운 주가 끊기지 않고 이어진 수.
     */
    private int countKeepWeeks(Set<Long> keptWeeks) {
        int keepWeeks = 0;
        while (keptWeeks.contains((long) keepWeeks)) {
            keepWeeks++;
        }
        return keepWeeks;
    }
}
