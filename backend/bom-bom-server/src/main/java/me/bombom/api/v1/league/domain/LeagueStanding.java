package me.bombom.api.v1.league.domain;

import java.time.DayOfWeek;
import java.util.List;
import lombok.NonNull;

/**
 * 한 조의 현재 순위표.
 *
 * @param ranked 1위부터 순위 순으로 늘어놓은 조원
 */
public record LeagueStanding(
        @NonNull LeagueZone zone,
        @NonNull List<LeagueMember> ranked
) {

    public static LeagueStanding of(@NonNull LeagueTier tier, @NonNull List<LeagueMember> groupMembers) {
        List<LeagueMember> ranked = groupMembers.stream()
                .sorted(LeagueMember.RANK_ORDER)
                .toList();
        return new LeagueStanding(LeagueZone.of(tier, ranked.size()), ranked);
    }

    public int rankOf(@NonNull Long memberId) {
        for (int index = 0; index < ranked.size(); index++) {
            if (ranked.get(index).getMemberId().equals(memberId)) {
                return index + 1;
            }
        }
        throw new IllegalArgumentException("조에 없는 회원입니다. memberId=" + memberId);
    }

    /**
     * 승급 구역의 마지막 순위를 앞서는 데 필요한 XP. 이미 승급 구역이면 0이고, 올라갈 단계가 없으면 null이다.
     */
    public Integer xpToPromotion(@NonNull Long memberId) {
        if (zone.promotionCount() == 0) {
            return null;
        }
        int rank = rankOf(memberId);
        if (rank <= zone.promotionCount()) {
            return 0;
        }
        int lastPromotedScore = ranked.get(zone.promotionCount() - 1).getScore();
        return lastPromotedScore - ranked.get(rank - 1).getScore() + 1;
    }

    public boolean isInDemotionZone(@NonNull Long memberId) {
        return zone.isDemotion(rankOf(memberId));
    }

    /**
     * 지금은 강등 구역이지만 오늘 하나만 읽으면 주 3일 보너스를 받아 벗어나는 조원.
     */
    public List<LeagueMember> findSavableByReadingOn(@NonNull DayOfWeek today) {
        if (zone.demotionCount() == 0) {
            return List.of();
        }
        int firstDemotedIndex = zone.memberCount() - zone.demotionCount();
        int lastSafeScore = ranked.get(firstDemotedIndex - 1).getScore();
        int gainedXp = LeagueXp.ofRead(1, false) + LeagueXp.ofReadDays(LeagueXp.KEEP_READ_DAYS);
        return ranked.subList(firstDemotedIndex, ranked.size())
                .stream()
                .filter(leagueMember -> leagueMember.countReadDays() == LeagueXp.KEEP_READ_DAYS - 1)
                .filter(leagueMember -> !leagueMember.getReadDays().contains(today))
                .filter(leagueMember -> leagueMember.getScore() + gainedXp > lastSafeScore)
                .toList();
    }
}
