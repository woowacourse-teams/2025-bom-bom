package me.bombom.api.v1.league.domain;

import lombok.NonNull;

/**
 * 이번 주 리그에 들어갈 회원. 같은 단계 안에서는 지난 기록이 좋은 순으로 늘어놓는다.
 *
 * @param startScore 꾸준함 보너스로 받고 시작하는 XP
 */
public record LeagueEntrant(
        @NonNull Long memberId,
        @NonNull LeagueTier tier,
        int startScore
) {

    public static LeagueEntrant from(@NonNull MemberLeague memberLeague) {
        return new LeagueEntrant(
                memberLeague.getMemberId(),
                memberLeague.getTier(),
                memberLeague.getKeepBonus()
        );
    }
}
