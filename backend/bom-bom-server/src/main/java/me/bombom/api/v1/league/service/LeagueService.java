package me.bombom.api.v1.league.service;

import static java.util.stream.Collectors.toMap;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.bombom.api.v1.badge.dto.MemberBadgesFlat;
import me.bombom.api.v1.badge.dto.response.BadgesResponse;
import me.bombom.api.v1.badge.service.BadgeService;
import me.bombom.api.v1.bomi.domain.BomiLook;
import me.bombom.api.v1.bomi.service.BomiService;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorContextKeys;
import me.bombom.api.v1.common.exception.ErrorDetail;
import me.bombom.api.v1.league.config.LeagueProperties;
import me.bombom.api.v1.league.domain.LeagueGroup;
import me.bombom.api.v1.league.domain.LeagueMember;
import me.bombom.api.v1.league.domain.LeagueStanding;
import me.bombom.api.v1.league.domain.LeagueTier;
import me.bombom.api.v1.league.domain.LeagueWeek;
import me.bombom.api.v1.league.domain.MemberLeague;
import me.bombom.api.v1.league.dto.LeagueMemberProfile;
import me.bombom.api.v1.league.dto.response.LeagueGroupMemberResponse;
import me.bombom.api.v1.league.dto.response.LeagueGroupResponse;
import me.bombom.api.v1.league.dto.response.LeagueLastResultResponse;
import me.bombom.api.v1.league.dto.response.LeagueOverviewResponse;
import me.bombom.api.v1.league.dto.response.MyLeagueRecordResponse;
import me.bombom.api.v1.league.dto.response.MyLeagueResponse;
import me.bombom.api.v1.league.repository.LeagueDemotionNotificationRepository;
import me.bombom.api.v1.league.repository.LeagueGroupRepository;
import me.bombom.api.v1.league.repository.LeagueMemberRepository;
import me.bombom.api.v1.league.repository.LeagueWeekRepository;
import me.bombom.api.v1.league.repository.MemberLeagueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LeagueService {

    private final LeagueWeekRepository leagueWeekRepository;
    private final LeagueGroupRepository leagueGroupRepository;
    private final LeagueMemberRepository leagueMemberRepository;
    private final LeagueDemotionNotificationRepository leagueDemotionNotificationRepository;
    private final MemberLeagueRepository memberLeagueRepository;
    private final BadgeService badgeService;
    private final BomiService bomiService;
    private final LeagueProperties leagueProperties;
    private final Clock clock;

    public LeagueOverviewResponse getOverview() {
        return findCurrentWeek()
                .map(week -> LeagueOverviewResponse.of(
                        week,
                        LocalDate.now(clock),
                        leagueGroupRepository.findGroupSizes(week.getId())
                ))
                .orElseGet(() -> LeagueOverviewResponse.beforeOpen(leagueProperties.startDate()));
    }

    public LeagueGroupResponse getGroup(LeagueTier tier, int groupNo) {
        LeagueGroup group = findCurrentWeek()
                .flatMap(week -> leagueGroupRepository.findByWeekIdAndTierAndGroupNo(week.getId(), tier, groupNo))
                .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                        .addContext(ErrorContextKeys.ENTITY_TYPE, "LeagueGroup")
                        .addContext("tier", tier)
                        .addContext("groupNo", groupNo));
        LeagueStanding standing = findStanding(group);
        return LeagueGroupResponse.of(group, standing.zone(), createMemberResponses(standing));
    }

    public MyLeagueResponse getMyLeague(Long memberId) {
        return findCurrentWeek()
                .flatMap(week -> leagueMemberRepository.findByWeekIdAndMemberId(week.getId(), memberId))
                .map(me -> MyLeagueResponse.of(createRecord(me), findUncheckedResult(memberId).orElse(null)))
                .orElseGet(MyLeagueResponse::notParticipating);
    }

    /**
     * 지난주 결과는 한 번만 보여 준다. 이미 확인했거나 결과가 없으면 아무 일도 하지 않는다.
     */
    @Transactional
    public void checkLastResult(Long memberId) {
        findLastResult(memberId).ifPresent(leagueMember -> leagueMember.checkResult(LocalDateTime.now(clock)));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void deleteAllByMemberId(Long memberId) {
        leagueDemotionNotificationRepository.bulkDeleteAllByMemberId(memberId);
        leagueMemberRepository.bulkDeleteAllByMemberId(memberId);
        memberLeagueRepository.bulkDeleteByMemberId(memberId);
    }

    /**
     * 가장 최근에 연 주. 월요일 0시에 새 주를 열기까지 잠깐은 막 끝난 주를 보여 준다.
     */
    private Optional<LeagueWeek> findCurrentWeek() {
        return leagueWeekRepository.findTopByOrderByStartDateDesc();
    }

    private LeagueStanding findStanding(LeagueGroup group) {
        return LeagueStanding.of(group.getTier(), leagueMemberRepository.findAllByGroupId(group.getId()));
    }

    private List<LeagueGroupMemberResponse> createMemberResponses(LeagueStanding standing) {
        List<Long> memberIds = standing.ranked()
                .stream()
                .map(LeagueMember::getMemberId)
                .toList();
        Map<Long, LeagueMemberProfile> profiles = leagueMemberRepository.findProfiles(memberIds)
                .stream()
                .collect(toMap(LeagueMemberProfile::memberId, Function.identity(), (first, second) -> first));
        Map<Long, MemberBadgesFlat> badges = badgeService.findRepresentativeBadges(memberIds, LocalDate.now(clock));
        Map<Long, BomiLook> bomiLooks = bomiService.findLooks(memberIds);
        List<LeagueGroupMemberResponse> responses = new ArrayList<>();
        for (LeagueMember leagueMember : standing.ranked()) {
            LeagueMemberProfile profile = profiles.get(leagueMember.getMemberId());
            if (profile == null) {
                log.warn("리그 조원의 회원 정보가 없어 목록에서 제외 - memberId={}", leagueMember.getMemberId());
                continue;
            }
            responses.add(LeagueGroupMemberResponse.of(
                    standing.rankOf(leagueMember.getMemberId()),
                    leagueMember,
                    profile,
                    BadgesResponse.from(badges.get(profile.memberId())),
                    bomiLooks.get(profile.memberId())
            ));
        }
        return responses;
    }

    private MyLeagueRecordResponse createRecord(LeagueMember me) {
        LeagueGroup group = findGroup(me);
        LeagueStanding standing = findStanding(group);
        int keepWeeks = memberLeagueRepository.findByMemberId(me.getMemberId())
                .map(MemberLeague::getKeepWeeks)
                .orElse(0);
        return MyLeagueRecordResponse.of(
                group,
                me,
                standing.rankOf(me.getMemberId()),
                standing.xpToPromotion(me.getMemberId()),
                keepWeeks
        );
    }

    private Optional<LeagueLastResultResponse> findUncheckedResult(Long memberId) {
        return findLastResult(memberId)
                .filter(LeagueMember::hasUncheckedResult)
                .map(this::createLastResult);
    }

    private LeagueLastResultResponse createLastResult(LeagueMember leagueMember) {
        LeagueGroup group = findGroup(leagueMember);
        int groupCount = leagueGroupRepository.countByWeekIdAndTier(group.getWeekId(), group.getTier());
        return LeagueLastResultResponse.of(group, groupCount, leagueMember);
    }

    private Optional<LeagueMember> findLastResult(Long memberId) {
        return leagueWeekRepository.findTopBySettledAtIsNotNullOrderByStartDateDesc()
                .flatMap(week -> leagueMemberRepository.findByWeekIdAndMemberId(week.getId(), memberId));
    }

    private LeagueGroup findGroup(LeagueMember leagueMember) {
        return leagueGroupRepository.findById(leagueMember.getGroupId())
                .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                        .addContext(ErrorContextKeys.ENTITY_TYPE, "LeagueGroup")
                        .addContext(ErrorContextKeys.MEMBER_ID, leagueMember.getMemberId())
                        .addContext("groupId", leagueMember.getGroupId()));
    }
}
