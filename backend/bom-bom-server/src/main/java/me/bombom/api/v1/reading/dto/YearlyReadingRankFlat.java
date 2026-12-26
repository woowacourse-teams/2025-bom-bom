package me.bombom.api.v1.reading.dto;

public record YearlyReadingRankFlat(

        Long memberId,
        String nickname,
        long rank,
        long readCount
) {
}
