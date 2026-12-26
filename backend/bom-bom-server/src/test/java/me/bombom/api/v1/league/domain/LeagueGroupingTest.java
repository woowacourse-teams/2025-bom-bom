package me.bombom.api.v1.league.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class LeagueGroupingTest {

    @Test
    void 성적순으로_지그재그_배치한다() {
        List<List<Integer>> groups = LeagueGrouping.group(rankedMembers(9), 3);

        assertThat(groups).containsExactly(
                List.of(1, 6, 7),
                List.of(2, 5, 8),
                List.of(3, 4, 9)
        );
    }

    @Test
    void 정원을_넘으면_인원이_비슷한_두_조로_나눈다() {
        List<List<Integer>> groups = LeagueGrouping.group(rankedMembers(21), LeagueGroup.CAPACITY);

        assertThat(groups).extracting(List::size).containsExactlyInAnyOrder(11, 10);
    }

    @Test
    void 정원_이하면_한_조다() {
        List<List<Integer>> groups = LeagueGrouping.group(rankedMembers(20), LeagueGroup.CAPACITY);

        assertThat(groups).containsExactly(rankedMembers(20));
    }

    @Test
    void 회원이_없으면_조도_없다() {
        assertThat(LeagueGrouping.group(List.of(), LeagueGroup.CAPACITY)).isEmpty();
    }

    private static List<Integer> rankedMembers(int count) {
        return IntStream.rangeClosed(1, count)
                .boxed()
                .toList();
    }
}
