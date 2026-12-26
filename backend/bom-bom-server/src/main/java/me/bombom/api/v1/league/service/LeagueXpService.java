package me.bombom.api.v1.league.service;

import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.league.config.LeagueProperties;
import me.bombom.api.v1.league.domain.LeagueMember;
import me.bombom.api.v1.league.domain.LeagueWeek;
import me.bombom.api.v1.league.domain.LeagueXp;
import me.bombom.api.v1.league.repository.LeagueMemberRepository;
import me.bombom.api.v1.league.repository.LeagueWeekRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LeagueXpService {

    private final LeagueWeekRepository leagueWeekRepository;
    private final LeagueMemberRepository leagueMemberRepository;
    private final LeagueProperties leagueProperties;

    /**
     * 같은 회원의 읽기가 동시에 들어와도 하루 3개 상한을 지키도록 회원의 이번 주 기록을 잠그고 더한다.
     *
     * @return 이번 주 리그에 아직 참여하지 않은 회원이면 false
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean addReadXp(
            Long weekId,
            Long memberId,
            LocalDateTime readAt,
            boolean arrivalDay
    ) {
        Optional<LeagueMember> leagueMember = leagueMemberRepository.findByWeekIdAndMemberIdForUpdate(weekId, memberId);
        leagueMember.ifPresent(found -> found.read(readAt, arrivalDay));
        return leagueMember.isPresent();
    }

    /**
     * @return 이번 주 리그가 아직 열리지 않아 다음 요청에서 다시 시도해야 하면 false.
     *         리그를 시작하기 전이거나 참여하지 않은 회원이면 남길 것이 없으므로 true다.
     */
    @Transactional
    public boolean addVisitXp(Long memberId, LocalDateTime visitedAt) {
        if (visitedAt.toLocalDate().isBefore(leagueProperties.startDate())) {
            return true;
        }
        Optional<LeagueWeek> week = leagueWeekRepository.findByStartDate(LeagueWeek.startDateOf(visitedAt.toLocalDate()));
        week.ifPresent(found -> leagueMemberRepository.recordVisit(
                found.getId(),
                memberId,
                LeagueMember.visitBitOf(visitedAt.getDayOfWeek()),
                LeagueXp.VISIT,
                visitedAt
        ));
        return week.isPresent();
    }
}
