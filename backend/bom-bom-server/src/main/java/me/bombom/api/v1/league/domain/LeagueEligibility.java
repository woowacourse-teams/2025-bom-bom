package me.bombom.api.v1.league.domain;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import me.bombom.api.v1.member.domain.Member;

/**
 * 리그에 참여할 수 있는 회원. 부하 테스트 계정만 뺀다.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class LeagueEligibility {

    public static boolean canJoin(@NonNull Member member) {
        return !Member.LOAD_TEST_PROVIDER.equals(member.getProvider());
    }
}
