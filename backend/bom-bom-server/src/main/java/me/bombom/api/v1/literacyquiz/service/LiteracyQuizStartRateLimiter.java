package me.bombom.api.v1.literacyquiz.service;

import java.time.Clock;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorDetail;
import me.bombom.api.v1.literacyquiz.config.LiteracyQuizProperties;
import org.springframework.stereotype.Component;

/**
 * IP당 시작 횟수를 한 시간 고정 창으로 센다. 이벤트 기간에만 쓰는 가벼운 남용 방지라 서버 메모리에 둔다.
 * - 서버마다 따로 세므로 실제 한도는 서버 수만큼 느슨하다.
 * - 창이 바뀌면 지난 창의 기록을 모두 지우므로 맵에는 지금 창의 키만 남는다.
 * - 지금 창의 키가 상한을 넘으면 새 키는 세지 않고 통과시킨다. 정상 사용자를 막지 않는 쪽을 택했다.
 * - IPv6는 한 사용자가 /64 대역을 통째로 쓰므로 앞 64비트로 묶어 센다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LiteracyQuizStartRateLimiter {

    private static final long WINDOW_SECONDS = 3600;
    private static final int IPV6_GROUP_COUNT = 8;
    private static final int IPV6_PREFIX_GROUP_COUNT = 4;

    private final LiteracyQuizProperties properties;
    private final Clock clock;
    private final Map<String, Integer> startCountsByKey = new HashMap<>();
    private long currentWindow = -1;
    private boolean capacityWarned;

    /**
     * 한도를 넘으면 429 예외를 던진다. DB를 쓰지 않으므로 트랜잭션 밖에서 먼저 부른다.
     */
    public void acquire(String clientIp) {
        if (!tryAcquire(clientIp)) {
            throw new CIllegalArgumentException(ErrorDetail.LITERACY_QUIZ_START_RATE_LIMIT_EXCEEDED)
                    .addContext("clientIp", clientIp);
        }
    }

    public synchronized boolean tryAcquire(String clientIp) {
        long window = clock.instant().getEpochSecond() / WINDOW_SECONDS;
        if (window != currentWindow) {
            startCountsByKey.clear();
            currentWindow = window;
            capacityWarned = false;
        }
        String key = toLimitKey(clientIp);
        if (!startCountsByKey.containsKey(key) && startCountsByKey.size() >= properties.startLimitMaxTrackedIps()) {
            warnCapacityOnce();
            return true;
        }
        int count = startCountsByKey.merge(key, 1, Integer::sum);
        if (count <= properties.startLimitPerHour()) {
            return true;
        }
        if (count == properties.startLimitPerHour() + 1) {
            log.warn("문해력 평가 시작 횟수 제한 초과 - limitKey={}", key);
        }
        return false;
    }

    /**
     * IPv6는 앞 네 그룹(/64)으로, 그 밖에는 IP 문자열 그대로 키를 만든다. 문자열만 다루며 DNS를 조회하지 않는다.
     */
    static String toLimitKey(String clientIp) {
        if (clientIp == null || !clientIp.contains(":")) {
            return String.valueOf(clientIp);
        }
        String[] groups = expandIpv6(clientIp.toLowerCase());
        if (groups == null) {
            return clientIp.toLowerCase();
        }
        StringBuilder prefix = new StringBuilder();
        for (int index = 0; index < IPV6_PREFIX_GROUP_COUNT; index++) {
            prefix.append(groups[index]).append(':');
        }
        return prefix.append(":/64").toString();
    }

    private static String[] expandIpv6(String address) {
        int doubleColonIndex = address.indexOf("::");
        if (doubleColonIndex != address.lastIndexOf("::")) {
            return null;
        }
        String head = doubleColonIndex < 0 ? address : address.substring(0, doubleColonIndex);
        String tail = doubleColonIndex < 0 ? "" : address.substring(doubleColonIndex + 2);
        String[] headGroups = splitGroups(head);
        String[] tailGroups = splitGroups(tail);
        if (headGroups == null || tailGroups == null) {
            return null;
        }
        int missing = IPV6_GROUP_COUNT - headGroups.length - tailGroups.length;
        if ((doubleColonIndex < 0 && missing != 0) || missing < 0) {
            return null;
        }
        String[] groups = new String[IPV6_GROUP_COUNT];
        int position = 0;
        for (String group : headGroups) {
            groups[position++] = group;
        }
        for (int index = 0; index < missing; index++) {
            groups[position++] = "0";
        }
        for (String group : tailGroups) {
            groups[position++] = group;
        }
        return groups;
    }

    /**
     * 콜론으로 나눈 그룹을 앞자리 0 없는 16진수로 바꾼다. 끝의 IPv4 표기(::ffff:1.2.3.4)는 두 그룹으로 센다.
     */
    private static String[] splitGroups(String part) {
        if (part.isEmpty()) {
            return new String[0];
        }
        String[] rawGroups = part.split(":", -1);
        int ipv4Extra = rawGroups[rawGroups.length - 1].contains(".") ? 1 : 0;
        String[] groups = new String[rawGroups.length + ipv4Extra];
        for (int index = 0; index < rawGroups.length; index++) {
            String rawGroup = rawGroups[index];
            if (rawGroup.contains(".")) {
                if (index != rawGroups.length - 1) {
                    return null;
                }
                groups[index] = "ipv4";
                groups[index + 1] = rawGroup;
                continue;
            }
            if (rawGroup.isEmpty() || rawGroup.length() > 4) {
                return null;
            }
            try {
                groups[index] = Integer.toHexString(Integer.parseInt(rawGroup, 16));
            } catch (NumberFormatException exception) {
                return null;
            }
        }
        return groups;
    }

    private void warnCapacityOnce() {
        if (!capacityWarned) {
            capacityWarned = true;
            log.warn("문해력 평가 시작 횟수 추적 상한 도달 - maxTrackedIps={}", properties.startLimitMaxTrackedIps());
        }
    }
}
