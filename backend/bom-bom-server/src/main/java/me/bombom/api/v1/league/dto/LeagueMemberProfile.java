package me.bombom.api.v1.league.dto;

/**
 * @param petLevel 봄이 캐릭터 단계. 아직 없으면 null이다.
 */
public record LeagueMemberProfile(
        Long memberId,
        String nickname,
        Integer petLevel
) {
}
