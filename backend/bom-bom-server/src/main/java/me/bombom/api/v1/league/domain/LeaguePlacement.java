package me.bombom.api.v1.league.domain;

import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;

/**
 * 리그를 처음 여는 주에 회원을 여덟 단계로 나누는 규칙. 점수가 높은 순으로 다이아몬드부터 채우고 남는 회원은 새싹이다.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class LeaguePlacement {

    private static final List<Seat> SEATS = List.of(
            new Seat(LeagueTier.DIAMOND, 20),
            new Seat(LeagueTier.VIBRANIUM, 20),
            new Seat(LeagueTier.RUBY, 20),
            new Seat(LeagueTier.EMERALD, 40),
            new Seat(LeagueTier.PLATINUM, 60),
            new Seat(LeagueTier.GOLD, 80),
            new Seat(LeagueTier.SILVER, 100)
    );

    /**
     * @param sortedCount 배치 점수가 높은 순으로 늘어놓은 회원 수
     * @return 같은 순서로 회원이 들어갈 단계
     */
    public static List<LeagueTier> place(int sortedCount) {
        List<LeagueTier> tiers = new ArrayList<>(sortedCount);
        for (Seat seat : SEATS) {
            for (int taken = 0; taken < seat.count() && tiers.size() < sortedCount; taken++) {
                tiers.add(seat.tier());
            }
        }
        while (tiers.size() < sortedCount) {
            tiers.add(LeagueTier.SPROUT);
        }
        return tiers;
    }

    private record Seat(
            @NonNull LeagueTier tier,
            int count
    ) {
    }
}
