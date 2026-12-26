package me.bombom.api.v1.reading.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.badge.dto.MemberBadgesFlat;
import me.bombom.api.v1.badge.dto.response.BadgesResponse;
import me.bombom.api.v1.badge.service.BadgeService;
import me.bombom.api.v1.bomi.domain.BomiLook;
import me.bombom.api.v1.bomi.service.BomiService;
import me.bombom.api.v1.league.domain.LeagueTier;
import me.bombom.api.v1.league.domain.MemberLeague;
import me.bombom.api.v1.league.repository.MemberLeagueRepository;
import me.bombom.api.v1.reading.domain.BestMonthlyRank;
import me.bombom.api.v1.reading.domain.MonthlyReadingRankHistory;
import me.bombom.api.v1.common.PreviousRanks;
import me.bombom.api.v1.reading.domain.ReadingRankingType;
import me.bombom.api.v1.reading.domain.RookiePeriod;
import me.bombom.api.v1.reading.domain.YearlyRankingPeriod;
import me.bombom.api.v1.reading.dto.RookieReadingRankFlat;
import me.bombom.api.v1.reading.dto.YearlyReadingRankFlat;
import me.bombom.api.v1.reading.dto.response.RookieReadingRankResponse;
import me.bombom.api.v1.reading.dto.response.RookieReadingRankingResponse;
import me.bombom.api.v1.reading.dto.response.YearlyReadingRankResponse;
import me.bombom.api.v1.reading.dto.response.YearlyReadingRankingResponse;
import me.bombom.api.v1.reading.repository.MonthlyReadingRankHistoryRepository;
import me.bombom.api.v1.reading.repository.MonthlyReadingRealtimeRepository;
import me.bombom.api.v1.reading.repository.YearlyReadingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReadingRankingService {

    private final DailyReadingRankService dailyReadingRankService;
    private final MonthlyReadingRealtimeRepository monthlyReadingRealtimeRepository;
    private final MonthlyReadingRankHistoryRepository monthlyReadingRankHistoryRepository;
    private final YearlyReadingRepository yearlyReadingRepository;
    private final BadgeService badgeService;
    private final BomiService bomiService;
    private final MemberLeagueRepository memberLeagueRepository;
    private final Clock clock;

    public RookieReadingRankingResponse getRookieReadingRank(int limit) {
        LocalDate today = LocalDate.now(clock);
        PreviousRanks previousRanks = dailyReadingRankService.getPreviousRanks(ReadingRankingType.ROOKIE);
        List<RookieReadingRankFlat> rookies = monthlyReadingRealtimeRepository.findRookieRanking(
                today,
                new RookiePeriod(today).joinedFrom(),
                previousRanks.rankedDate(),
                limit
        );
        List<Long> memberIds = rookies.stream()
                .map(RookieReadingRankFlat::memberId)
                .toList();
        Map<Long, LeagueTier> leagueTiers = findLeagueTiers(memberIds);
        Map<Long, MemberBadgesFlat> badges = badgeService.findRepresentativeBadges(memberIds, today);
        Map<Long, BomiLook> bomiLooks = bomiService.findLooks(memberIds);
        return new RookieReadingRankingResponse(rookies.stream()
                .map(rookie -> RookieReadingRankResponse.of(
                        rookie,
                        previousRanks.compare(rookie.rank(), rookie.previousRank()),
                        leagueTiers.get(rookie.memberId()),
                        BadgesResponse.from(badges.get(rookie.memberId())),
                        bomiLooks.get(rookie.memberId())
                ))
                .toList());
    }

    public YearlyReadingRankingResponse getYearlyReadingRank(int limit) {
        LocalDate today = LocalDate.now(clock);
        YearlyRankingPeriod period = YearlyRankingPeriod.from(today);
        List<YearlyReadingRankFlat> readers = yearlyReadingRepository.findYearlyRanking(
                period.year(),
                !period.isClosed(),
                limit
        );
        List<Long> memberIds = readers.stream()
                .map(YearlyReadingRankFlat::memberId)
                .toList();
        Map<Long, BestMonthlyRank> bestMonthlyRanks = findBestMonthlyRanks(memberIds, period);
        Map<Long, LeagueTier> leagueTiers = findLeagueTiers(memberIds);
        Map<Long, MemberBadgesFlat> badges = badgeService.findRepresentativeBadges(memberIds, today);
        Map<Long, BomiLook> bomiLooks = bomiService.findLooks(memberIds);
        return YearlyReadingRankingResponse.of(
                period,
                yearlyReadingRepository.findYearlyTotal(period.year(), !period.isClosed()),
                readers.stream()
                        .map(reader -> YearlyReadingRankResponse.of(
                                reader,
                                bestMonthlyRanks.get(reader.memberId()),
                                leagueTiers.get(reader.memberId()),
                                BadgesResponse.from(badges.get(reader.memberId())),
                                bomiLooks.get(reader.memberId())
                        ))
                        .toList()
        );
    }

    private Map<Long, LeagueTier> findLeagueTiers(Collection<Long> memberIds) {
        return memberLeagueRepository.findAllByMemberIdIn(memberIds)
                .stream()
                .collect(Collectors.toMap(MemberLeague::getMemberId, MemberLeague::getTier));
    }

    private Map<Long, BestMonthlyRank> findBestMonthlyRanks(Collection<Long> memberIds, YearlyRankingPeriod period) {
        return monthlyReadingRankHistoryRepository.findAllRead(memberIds, period.firstMonth(), period.lastMonth())
                .stream()
                .collect(Collectors.groupingBy(
                        MonthlyReadingRankHistory::getMemberId,
                        Collectors.collectingAndThen(Collectors.toList(), BestMonthlyRank::from)
                ));
    }
}
