package me.bombom.api.v1.common;

import java.time.LocalDate;

/**
 * 오늘 순위와 견줄 어제 순위.
 *
 * @param comparable 어제 순위가 남아 있는지. 없을 때 견주면 모두 새로 들어온 것처럼 보이므로 변동을 비운다.
 */
public record PreviousRanks(LocalDate rankedDate, boolean comparable) {

    public static PreviousRanks incomparable(LocalDate rankedDate) {
        return new PreviousRanks(rankedDate, false);
    }

    public RankChange compare(long rank, Long previousRank) {
        if (!comparable) {
            return RankChange.NONE;
        }
        if (previousRank == null) {
            return RankChange.NEW;
        }
        return new RankChange(previousRank - rank, false);
    }
}
