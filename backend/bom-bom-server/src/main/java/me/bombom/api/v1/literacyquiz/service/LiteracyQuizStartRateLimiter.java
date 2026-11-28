package me.bombom.api.v1.literacyquiz.service;

import java.time.Clock;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.bombom.api.v1.literacyquiz.config.LiteracyQuizProperties;
import org.springframework.stereotype.Component;

/**
 * IP당 시작 횟수를 한 시간 고정 창으로 센다. 이벤트 기간에만 쓰는 가벼운 남용 방지라 서버 메모리에 둔다.
 * 서버마다 따로 세므로 실제 한도는 서버 수만큼 느슨하다. 창이 바뀌면 지난 기록을 모두 지워 메모리가 쌓이지 않는다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LiteracyQuizStartRateLimiter {

    private static final long WINDOW_SECONDS = 3600;

    private final LiteracyQuizProperties properties;
    private final Clock clock;
    private final Map<String, Integer> startCountsByIp = new HashMap<>();
    private long currentWindow = -1;

    public synchronized boolean tryAcquire(String clientIp) {
        long window = clock.instant().getEpochSecond() / WINDOW_SECONDS;
        if (window != currentWindow) {
            startCountsByIp.clear();
            currentWindow = window;
        }
        int count = startCountsByIp.merge(clientIp, 1, Integer::sum);
        if (count <= properties.startLimitPerHour()) {
            return true;
        }
        if (count == properties.startLimitPerHour() + 1) {
            log.warn("문해력 평가 시작 횟수 제한 초과 - clientIp={}", clientIp);
        }
        return false;
    }
}
