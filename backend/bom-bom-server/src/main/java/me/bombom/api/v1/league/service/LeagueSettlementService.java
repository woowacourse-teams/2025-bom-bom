package me.bombom.api.v1.league.service;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toMap;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.bombom.api.v1.league.domain.LeagueEntrant;
import me.bombom.api.v1.league.domain.LeagueGroup;
import me.bombom.api.v1.league.domain.LeagueMember;
import me.bombom.api.v1.league.domain.LeagueStanding;
import me.bombom.api.v1.league.domain.LeagueTier;
import me.bombom.api.v1.league.domain.LeagueWeek;
import me.bombom.api.v1.league.domain.MemberLeague;
import me.bombom.api.v1.league.repository.LeagueGroupRepository;
import me.bombom.api.v1.league.repository.LeagueMemberRepository;
import me.bombom.api.v1.league.repository.MemberLeagueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 끝난 주의 순위를 확정하고 단계와 꾸준함을 바꾼다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LeagueSettlementService {

    private final LeagueGroupRepository leagueGroupRepository;
    private final LeagueMemberRepository leagueMemberRepository;
    private final MemberLeagueRepository memberLeagueRepository;

    /**
     * @return 다음 주에도 남는 회원. 지난주 성적이 좋은 순이다.
     */
    @Transactional
    public List<LeagueEntrant> settle(LeagueWeek week, LocalDateTime now) {
        List<LeagueMember> leagueMembers = leagueMemberRepository.findAllByWeekId(week.getId());
        closeGroups(week, leagueMembers);
        week.settle(now);

        List<LeagueEntrant> entrants = moveTiers(leagueMembers, now);
        log.info("리그 마감 완료 - weekStartDate={}, members={}, nextMembers={}",
                week.getStartDate(), leagueMembers.size(), entrants.size());
        return entrants;
    }

    private void closeGroups(LeagueWeek week, List<LeagueMember> leagueMembers) {
        Map<Long, LeagueTier> tiersByGroupId = leagueGroupRepository.findAllByWeekId(week.getId())
                .stream()
                .collect(toMap(LeagueGroup::getId, LeagueGroup::getTier));
        leagueMembers.stream()
                .collect(groupingBy(LeagueMember::getGroupId))
                .forEach((groupId, groupMembers) -> closeGroup(tiersByGroupId.get(groupId), groupMembers));
    }

    private void closeGroup(LeagueTier tier, List<LeagueMember> groupMembers) {
        LeagueStanding standing = LeagueStanding.of(tier, groupMembers);
        for (LeagueMember leagueMember : standing.ranked()) {
            int rank = standing.rankOf(leagueMember.getMemberId());
            leagueMember.close(rank, standing.zone().judge(rank, leagueMember.hasRead()));
        }
    }

    private List<LeagueEntrant> moveTiers(List<LeagueMember> leagueMembers, LocalDateTime now) {
        Map<Long, MemberLeague> memberLeagues = memberLeagueRepository.findAll()
                .stream()
                .collect(toMap(MemberLeague::getMemberId, Function.identity()));
        List<LeagueMember> strongestFirst = leagueMembers.stream()
                .filter(leagueMember -> memberLeagues.containsKey(leagueMember.getMemberId()))
                .sorted(LeagueMember.RANK_ORDER)
                .toList();

        List<LeagueEntrant> entrants = new ArrayList<>();
        for (LeagueMember leagueMember : strongestFirst) {
            MemberLeague memberLeague = memberLeagues.get(leagueMember.getMemberId());
            memberLeague.closeWeek(leagueMember);
            if (memberLeague.isDropped()) {
                drop(leagueMember, memberLeague, now);
                continue;
            }
            entrants.add(LeagueEntrant.from(memberLeague));
        }
        return entrants;
    }

    /**
     * 다시 읽으면 새싹에서 시작하므로 빠지기 전의 지난주 결과는 확인한 것으로 두고 보여 주지 않는다.
     */
    private void drop(
            LeagueMember leagueMember,
            MemberLeague memberLeague,
            LocalDateTime now
    ) {
        memberLeagueRepository.delete(memberLeague);
        leagueMember.checkResult(now);
    }
}
