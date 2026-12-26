package me.bombom.api.v1.league.domain;

import lombok.NonNull;

/**
 * 한 조에서 위 단계로 올라가는 인원과 아래 단계로 내려가는 인원. 상·하위 25%씩이고 20명이면 5명씩이다.
 *
 * <p>새싹은 내려가지 않고 다이아몬드는 올라가지 않는다. 인원이 적어 두 구역이 겹치면 승급을 먼저 채우고,
 * 혼자인 조에서는 겨룰 상대가 없으므로 강등하지 않는다.
 */
public record LeagueZone(
        int memberCount,
        int promotionCount,
        int demotionCount
) {

    private static final int ZONE_DIVISOR = 4;

    public static LeagueZone of(@NonNull LeagueTier tier, int memberCount) {
        int zoneSize = Math.max(1, memberCount / ZONE_DIVISOR);
        int promotionCount = tier.isHighest() ? 0 : Math.min(zoneSize, memberCount);
        if (tier.isLowest() || memberCount < 2) {
            return new LeagueZone(memberCount, promotionCount, 0);
        }
        return new LeagueZone(memberCount, promotionCount, Math.min(zoneSize, memberCount - promotionCount));
    }

    /**
     * 하나도 읽지 않은 회원은 순위가 승급 구역이어도 올라가지 않는다.
     */
    public LeagueResult judge(int rank, boolean hasRead) {
        if (rank <= promotionCount) {
            return hasRead ? LeagueResult.PROMOTED : LeagueResult.STAYED;
        }
        return isDemotion(rank) ? LeagueResult.DEMOTED : LeagueResult.STAYED;
    }

    public boolean isDemotion(int rank) {
        return rank > memberCount - demotionCount;
    }
}
