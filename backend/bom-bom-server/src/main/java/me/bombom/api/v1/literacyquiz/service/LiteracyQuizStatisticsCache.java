package me.bombom.api.v1.literacyquiz.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.literacyquiz.dto.response.LiteracyQuizSummaryResponse;
import org.springframework.stereotype.Component;

/**
 * 시작 화면 요약과 참여자 수를 서버 메모리에 15초 동안 담아 둔다. 여러 사람이 같은 값을 보는 숫자라 조금 늦어도 된다.
 * 시계가 거꾸로 가면(테스트에서 시각을 되돌리는 경우 포함) 새로 읽는다.
 */
@Component
@RequiredArgsConstructor
public class LiteracyQuizStatisticsCache {

    private static final Duration TIME_TO_LIVE = Duration.ofSeconds(15);

    private final Clock clock;

    private volatile CachedValue<LiteracyQuizSummaryResponse> summary;
    private volatile CachedValue<Long> participantCount;

    public LiteracyQuizSummaryResponse getSummary(Supplier<LiteracyQuizSummaryResponse> loader) {
        Instant now = clock.instant();
        CachedValue<LiteracyQuizSummaryResponse> cached = summary;
        if (cached != null && cached.isFreshAt(now)) {
            return cached.value();
        }
        LiteracyQuizSummaryResponse loaded = loader.get();
        summary = new CachedValue<>(loaded, now);
        return loaded;
    }

    public long getParticipantCount(Supplier<Long> loader) {
        Instant now = clock.instant();
        CachedValue<Long> cached = participantCount;
        if (cached != null && cached.isFreshAt(now)) {
            return cached.value();
        }
        long loaded = loader.get();
        participantCount = new CachedValue<>(loaded, now);
        return loaded;
    }

    private record CachedValue<T>(T value, Instant loadedAt) {

        boolean isFreshAt(Instant now) {
            return !now.isBefore(loadedAt) && now.isBefore(loadedAt.plus(TIME_TO_LIVE));
        }
    }
}
