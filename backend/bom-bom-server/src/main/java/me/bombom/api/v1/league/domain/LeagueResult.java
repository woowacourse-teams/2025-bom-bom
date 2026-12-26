package me.bombom.api.v1.league.domain;

import lombok.NonNull;

public enum LeagueResult {

    PROMOTED,
    STAYED,
    DEMOTED,
    ;

    public LeagueTier nextTier(@NonNull LeagueTier tier) {
        return switch (this) {
            case PROMOTED -> tier.higher();
            case STAYED -> tier;
            case DEMOTED -> tier.lower();
        };
    }
}
