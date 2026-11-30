package news.bombom.notification.dto.response.stats;

import java.util.List;
import java.util.Map;
import news.bombom.notification.domain.NotificationCategory;
import news.bombom.notification.domain.NotificationStatus;

/**
 * statusCounts, deviceSends, skippedAllDevices는 토픽 발송(TOPIC)이면 null이다.
 * openRate는 발송일 코호트로 MEMBER면 openedOfSent ÷ (SENT − skippedAllDevices),
 * TOPIC이면 openedOfSent ÷ estimatedRecipients(근사)이고 분모가 0이면 null이다.
 *
 * @param failureReasons      실패 사유. unit이 NOTIFICATION(알림 건수)인 사유가 먼저, DEVICE_ATTEMPT(기기별 발송 시도 수)인
 *                            사유가 뒤에 오며 같은 단위 안에서 많은 순으로 정렬한다
 * @param openedOfSent        기간에 보낸 알림 중 한 번이라도 열린 수(열린 시점 무관). TOPIC은 기간에 발송된 스케줄의
 *                            (scheduleId, memberId) 단위. 같은 카테고리 daily opened의 합과 같다
 * @param consentingMembers   조회 시점의 수신 동의 회원 수
 * @param estimatedRecipients TOPIC만. 기간에 발송된 스케줄의 발송 시점 수신 동의 회원 수 합. MEMBER는 null
 * @param skippedAllDevices   MEMBER만. statusCounts의 SENT 중 모든 기기가 알림을 꺼 둬 실제로는 도착하지 않은 알림 수.
 *                            열림률 분모에서 뺀다. TOPIC은 null
 */
public record CategoryStatsResponse(
        NotificationCategory category,
        DeliveryMode deliveryMode,
        Map<NotificationStatus, Long> statusCounts,
        List<FailureReasonResponse> failureReasons,
        DeviceSendsResponse deviceSends,
        OpensResponse opens,
        long openedOfSent,
        Double openRate,
        Long medianSecondsToOpen,
        long consentingMembers,
        Long estimatedRecipients,
        Long skippedAllDevices
) {

    public enum DeliveryMode {
        MEMBER,
        TOPIC
    }

    /**
     * @param unit count의 단위. NOTIFICATION은 알림 건수(예: 토큰 없음), DEVICE_ATTEMPT는 기기별 발송 시도 수(FCM 에러 코드)
     */
    public record FailureReasonResponse(String reason, long count, FailureReasonUnit unit) {
    }

    public enum FailureReasonUnit {
        NOTIFICATION,
        DEVICE_ATTEMPT
    }

    public record DeviceSendsResponse(long success, long failure) {
    }

    public record OpensResponse(long linked, long uniqueLinked, long unlinked) {
    }
}
