package me.bombom.api.v1.league.domain;

import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;

/**
 * 한 단계의 회원을 조로 나눈다.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class LeagueGrouping {

    /**
     * 성적순으로 1조→N조, 다시 N조→1조로 지그재그 배치한다. 잘하는 회원이 한 조에 몰리지 않고, 조 인원도 한 명 넘게 차이 나지 않는다.
     */
    public static <T> List<List<T>> group(@NonNull List<T> sortedEntrants, int capacity) {
        int groupCount = Math.ceilDiv(sortedEntrants.size(), capacity);
        List<List<T>> groups = new ArrayList<>();
        for (int index = 0; index < groupCount; index++) {
            groups.add(new ArrayList<>());
        }
        for (int order = 0; order < sortedEntrants.size(); order++) {
            int position = order % groupCount;
            boolean forward = order / groupCount % 2 == 0;
            groups.get(forward ? position : groupCount - 1 - position).add(sortedEntrants.get(order));
        }
        return groups;
    }
}
