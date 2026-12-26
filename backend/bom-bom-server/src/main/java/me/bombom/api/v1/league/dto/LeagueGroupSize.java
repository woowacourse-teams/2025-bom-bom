package me.bombom.api.v1.league.dto;

import java.util.Comparator;
import me.bombom.api.v1.league.domain.LeagueGroup;
import me.bombom.api.v1.league.domain.LeagueTier;

public record LeagueGroupSize(
        Long groupId,
        LeagueTier tier,
        int groupNo,
        long memberCount
) {

    public static final Comparator<LeagueGroupSize> EMPTIEST_FIRST = Comparator
            .comparing(LeagueGroupSize::memberCount)
            .thenComparing(LeagueGroupSize::groupNo);

    public boolean hasVacancy() {
        return memberCount < LeagueGroup.CAPACITY;
    }
}
