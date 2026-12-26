package me.bombom.api.v1.reading.dto;

public record RookieReadingRankFlat(

        Long memberId,
        String nickname,
        long rank,
        long readCount,
        long joinedDays,
        Long previousRank
) {
}
