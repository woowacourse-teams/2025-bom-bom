package me.bombom.api.v1.newsletter.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;

class NewsletterRanksTest {

    @Test
    void 구독자가_많은_순서로_매기고_같으면_공동_순위다() {
        Map<Long, Integer> ranks = NewsletterRanks.bySubscriberCount(Map.of(1L, 10L, 2L, 30L, 3L, 10L, 4L, 5L));

        assertThat(ranks).containsExactlyInAnyOrderEntriesOf(Map.of(2L, 1, 1L, 2, 3L, 2, 4L, 4));
    }

    @Test
    void 열독률은_받은_글_중_읽은_글의_비율로_매긴다() {
        Map<Long, Integer> ranks = NewsletterRanks.byReadRate(
                Map.of(1L, 1_000L, 2L, 300L, 3L, 400L),
                Map.of(1L, 400L, 2L, 150L)
        );

        assertThat(ranks).containsExactlyInAnyOrderEntriesOf(Map.of(2L, 1, 1L, 2, 3L, 3));
    }

    @Test
    void 받은_글이_300개보다_적으면_열독률_순위에서_뺀다() {
        Map<Long, Integer> ranks = NewsletterRanks.byReadRate(
                Map.of(1L, 299L, 2L, 300L),
                Map.of(1L, 299L, 2L, 1L)
        );

        assertThat(ranks).containsExactlyEntriesOf(Map.of(2L, 1));
    }
}
