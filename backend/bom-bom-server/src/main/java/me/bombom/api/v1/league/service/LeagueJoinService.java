package me.bombom.api.v1.league.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorContextKeys;
import me.bombom.api.v1.common.exception.ErrorDetail;
import me.bombom.api.v1.league.domain.LeagueEligibility;
import me.bombom.api.v1.league.domain.LeagueGroup;
import me.bombom.api.v1.league.domain.LeagueMember;
import me.bombom.api.v1.league.domain.LeagueTier;
import me.bombom.api.v1.league.domain.LeagueWeek;
import me.bombom.api.v1.league.domain.MemberLeague;
import me.bombom.api.v1.league.dto.LeagueGroupSize;
import me.bombom.api.v1.league.repository.LeagueGroupRepository;
import me.bombom.api.v1.league.repository.LeagueMemberRepository;
import me.bombom.api.v1.league.repository.LeagueWeekRepository;
import me.bombom.api.v1.league.repository.MemberLeagueRepository;
import me.bombom.api.v1.member.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 주중에 처음 읽은 회원을 새싹 조의 빈자리에 넣는다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LeagueJoinService {

    private final LeagueWeekRepository leagueWeekRepository;
    private final LeagueGroupRepository leagueGroupRepository;
    private final LeagueMemberRepository leagueMemberRepository;
    private final MemberLeagueRepository memberLeagueRepository;
    private final MemberRepository memberRepository;

    /**
     * 주 행을 잠가 참여를 한 명씩 처리한다. 그래야 같은 빈자리에 두 명이 들어가 조가 20명을 넘지 않는다.
     *
     * <p>잠금이 이 트랜잭션의 첫 조회여야 한다. REPEATABLE READ는 첫 일반 조회 때 본 상태로 고정되므로,
     * 잠그기 전에 무언가 조회하면 앞사람이 방금 채운 자리가 보이지 않는다.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void joinIfAbsent(
            Long weekId,
            Long memberId,
            LocalDateTime joinedAt
    ) {
        LeagueWeek week = leagueWeekRepository.findByIdForUpdate(weekId)
                .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                        .addContext(ErrorContextKeys.ENTITY_TYPE, "LeagueWeek")
                        .addContext("weekId", weekId));
        if (!week.accepts(joinedAt)
                || leagueMemberRepository.existsByWeekIdAndMemberId(weekId, memberId)
                || !canJoin(memberId)) {
            return;
        }
        join(week, memberId, joinedAt);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public LeagueMember join(
            LeagueWeek week,
            Long memberId,
            LocalDateTime joinedAt
    ) {
        MemberLeague memberLeague = memberLeagueRepository.findByMemberId(memberId)
                .orElseGet(() -> memberLeagueRepository.save(MemberLeague.join(memberId)));
        Long groupId = findOrCreateGroup(week.getId(), memberLeague.getTier());
        log.info("리그 참여 - memberId={}, tier={}, groupId={}", memberId, memberLeague.getTier(), groupId);
        return leagueMemberRepository.save(LeagueMember.builder()
                .weekId(week.getId())
                .memberId(memberId)
                .groupId(groupId)
                .score(memberLeague.getKeepBonus())
                .reachedAt(joinedAt)
                .build());
    }

    private boolean canJoin(Long memberId) {
        return memberRepository.findById(memberId)
                .filter(LeagueEligibility::canJoin)
                .isPresent();
    }

    private Long findOrCreateGroup(Long weekId, LeagueTier tier) {
        List<LeagueGroupSize> groupSizes = leagueGroupRepository.findGroupSizes(weekId)
                .stream()
                .filter(groupSize -> groupSize.tier() == tier)
                .toList();
        Optional<Long> vacantGroupId = groupSizes.stream()
                .filter(LeagueGroupSize::hasVacancy)
                .min(LeagueGroupSize.EMPTIEST_FIRST)
                .map(LeagueGroupSize::groupId);
        return vacantGroupId.orElseGet(() -> createGroup(weekId, tier, groupSizes.size()));
    }

    private Long createGroup(
            Long weekId,
            LeagueTier tier,
            int groupCount
    ) {
        return leagueGroupRepository.save(LeagueGroup.builder()
                        .weekId(weekId)
                        .tier(tier)
                        .groupNo(LeagueGroup.FIRST_GROUP_NO + groupCount)
                        .build())
                .getId();
    }
}
