package me.bombom.api.v1.league.service;

import static java.util.stream.Collectors.groupingBy;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.bombom.api.v1.league.domain.LeagueDemotionNotification;
import me.bombom.api.v1.league.domain.LeagueGroup;
import me.bombom.api.v1.league.domain.LeagueMember;
import me.bombom.api.v1.league.domain.LeagueStanding;
import me.bombom.api.v1.league.domain.LeagueWeek;
import me.bombom.api.v1.league.repository.LeagueDemotionNotificationRepository;
import me.bombom.api.v1.league.repository.LeagueGroupRepository;
import me.bombom.api.v1.league.repository.LeagueMemberRepository;
import me.bombom.api.v1.league.repository.LeagueWeekRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LeagueDemotionNotificationService {

    private final LeagueWeekRepository leagueWeekRepository;
    private final LeagueGroupRepository leagueGroupRepository;
    private final LeagueMemberRepository leagueMemberRepository;
    private final LeagueDemotionNotificationRepository leagueDemotionNotificationRepository;
    private final Clock clock;

    @Transactional
    public void createForThisWeekIfAbsent() {
        LocalDate today = LocalDate.now(clock);
        leagueWeekRepository.findByStartDate(LeagueWeek.startDateOf(today))
                .filter(week -> !leagueDemotionNotificationRepository.existsByWeekId(week.getId()))
                .ifPresent(week -> create(week, today.getDayOfWeek()));
    }

    private void create(LeagueWeek week, DayOfWeek today) {
        Map<Long, List<LeagueMember>> membersByGroupId = leagueMemberRepository.findAllByWeekId(week.getId())
                .stream()
                .collect(groupingBy(LeagueMember::getGroupId));
        List<LeagueDemotionNotification> notifications = leagueGroupRepository.findAllByWeekId(week.getId())
                .stream()
                .flatMap(group -> findSavable(group, membersByGroupId, today)
                        .stream()
                        .map(leagueMember -> LeagueDemotionNotification.createPending(leagueMember, group.getTier())))
                .toList();
        leagueDemotionNotificationRepository.saveAll(notifications);
        log.info("리그 강등 알림 적재 완료 - weekStartDate={}, count={}", week.getStartDate(), notifications.size());
    }

    private static List<LeagueMember> findSavable(
            LeagueGroup group,
            Map<Long, List<LeagueMember>> membersByGroupId,
            DayOfWeek today
    ) {
        List<LeagueMember> groupMembers = membersByGroupId.getOrDefault(group.getId(), List.of());
        return LeagueStanding.of(group.getTier(), groupMembers).findSavableByReadingOn(today);
    }
}
