package me.bombom.api.v1.league.service;

import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.league.domain.LeagueWeek;
import me.bombom.api.v1.league.repository.LeagueWeekRepository;
import org.springframework.stereotype.Service;

/**
 * 읽기 한 건을 이번 주 리그에 반영한다. 참여와 XP를 서로 다른 짧은 트랜잭션으로 나눠, 주 행을 잠근 채 XP까지 계산하지 않는다.
 */
@Service
@RequiredArgsConstructor
public class LeagueReadService {

    private final LeagueWeekRepository leagueWeekRepository;
    private final LeagueJoinService leagueJoinService;
    private final LeagueXpService leagueXpService;

    /**
     * @param arrivalDay 도착한 날에 읽었는지
     */
    public void recordRead(
            Long memberId,
            LocalDateTime readAt,
            boolean arrivalDay
    ) {
        Optional<Long> weekId = leagueWeekRepository.findByStartDate(LeagueWeek.startDateOf(readAt.toLocalDate()))
                .filter(week -> week.accepts(readAt))
                .map(LeagueWeek::getId);
        if (weekId.isEmpty() || leagueXpService.addReadXp(weekId.get(), memberId, readAt, arrivalDay)) {
            return;
        }
        leagueJoinService.joinIfAbsent(weekId.get(), memberId, readAt);
        leagueXpService.addReadXp(weekId.get(), memberId, readAt, arrivalDay);
    }
}
