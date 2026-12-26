package news.bombom.notification.repository;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import news.bombom.notification.domain.DevicePlatform;
import news.bombom.notification.domain.NotificationCategory;
import news.bombom.notification.domain.NotificationStatus;
import news.bombom.notification.domain.SendResult.SendStatus;
import org.springframework.stereotype.Repository;

/**
 * 어드민 알림 지표 집계 쿼리. 기간은 [start, end) 범위다.
 */
@Repository
@RequiredArgsConstructor
public class NotificationStatsQueryRepository {

    /**
     * (scheduleId, memberId) 조합을 COUNT(DISTINCT)로 세기 위한 문자열 키. memberId가 없는 열림은 0으로 묶는다.
     */
    private static final String SCHEDULE_MEMBER_KEY =
            "CONCAT(STR(o.scheduleId), ':', STR(COALESCE(o.memberId, 0)))";

    /**
     * 회원별 발송 카테고리의 알림 row 엔티티 이름. 쿼리 문자열에 들어가므로 상수로만 관리한다.
     */
    private static final Map<NotificationCategory, String> MEMBER_NOTIFICATION_ENTITIES = Map.of(
            NotificationCategory.ARTICLE, "ArticleArrivalNotification",
            NotificationCategory.CHALLENGE_START, "ChallengeStartNotification",
            NotificationCategory.CHALLENGE_TODO_REMINDER, "ChallengeTodoReminderNotification",
            NotificationCategory.INQUIRY_MESSAGE_ARRIVAL, "InquiryMessageArrivalNotification",
            NotificationCategory.LEAGUE_DEMOTION, "LeagueDemotionNotification"
    );

    /**
     * 열림을 알림 row와 이을 때 열림을 기록한 회원이 알림을 받은 회원과 같은지 확인한다.
     * 다른 회원 id로 기록된 열림(알림 id 순회 등)이 지표에 들어가지 않게 한다.
     */
    private static final String OPEN_MEMBER_MATCHES_NOTIFICATION = "o.memberId = n.memberId";

    private final EntityManager entityManager;

    public Map<NotificationStatus, Long> countByStatus(NotificationCategory category,
                                                       LocalDateTime start, LocalDateTime end) {
        List<Object[]> rows = entityManager.createQuery(
                        "SELECT n.status, COUNT(n) FROM " + entityName(category) + " n"
                                + " WHERE n.createdAt >= :start AND n.createdAt < :end"
                                + " GROUP BY n.status", Object[].class)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();

        Map<NotificationStatus, Long> counts = new EnumMap<>(NotificationStatus.class);
        rows.forEach(row -> counts.put((NotificationStatus) row[0], (Long) row[1]));
        return counts;
    }

    public long countByLastError(NotificationCategory category, String lastError,
                                 LocalDateTime start, LocalDateTime end) {
        return entityManager.createQuery(
                        "SELECT COUNT(n) FROM " + entityName(category) + " n"
                                + " WHERE n.lastError = :lastError"
                                + " AND n.status IN (:statuses)"
                                + " AND n.createdAt >= :start AND n.createdAt < :end", Long.class)
                .setParameter("lastError", lastError)
                .setParameter("statuses", List.of(NotificationStatus.FAILED, NotificationStatus.DEAD))
                .setParameter("start", start)
                .setParameter("end", end)
                .getSingleResult();
    }

    /**
     * 재시도를 소진해 실패 테이블로 옮겨진 아티클 알림 수. 원본 row는 삭제되므로 DEAD 집계에 더한다.
     */
    public long countMovedArticleFailures(LocalDateTime start, LocalDateTime end) {
        return entityManager.createQuery(
                        "SELECT COUNT(f) FROM ArticleArrivalNotificationFailed f"
                                + " WHERE f.createdAt >= :start AND f.createdAt < :end", Long.class)
                .setParameter("start", start)
                .setParameter("end", end)
                .getSingleResult();
    }

    public long countMovedArticleFailuresByLastError(String lastError, LocalDateTime start, LocalDateTime end) {
        return entityManager.createQuery(
                        "SELECT COUNT(f) FROM ArticleArrivalNotificationFailed f"
                                + " WHERE f.lastError = :lastError"
                                + " AND f.createdAt >= :start AND f.createdAt < :end", Long.class)
                .setParameter("lastError", lastError)
                .setParameter("start", start)
                .setParameter("end", end)
                .getSingleResult();
    }

    public Map<SendStatus, Long> countDeviceSendsByStatus(NotificationCategory category,
                                                          LocalDateTime start, LocalDateTime end) {
        List<Object[]> rows = entityManager.createQuery(
                        "SELECT l.status, COUNT(l) FROM NotificationDeviceSendLog l"
                                + " WHERE l.category = :category AND l.sentAt >= :start AND l.sentAt < :end"
                                + " GROUP BY l.status", Object[].class)
                .setParameter("category", category)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();

        Map<SendStatus, Long> counts = new EnumMap<>(SendStatus.class);
        rows.forEach(row -> counts.put((SendStatus) row[0], (Long) row[1]));
        return counts;
    }

    /**
     * 기기별 발송 실패를 에러 코드별로 센다. 에러 코드가 없으면 null 키로 묶인다.
     */
    public Map<String, Long> countDeviceFailuresByErrorCode(NotificationCategory category,
                                                            LocalDateTime start, LocalDateTime end) {
        List<Object[]> rows = entityManager.createQuery(
                        "SELECT l.errorCode, COUNT(l) FROM NotificationDeviceSendLog l"
                                + " WHERE l.category = :category AND l.status = :status"
                                + " AND l.sentAt >= :start AND l.sentAt < :end"
                                + " GROUP BY l.errorCode", Object[].class)
                .setParameter("category", category)
                .setParameter("status", SendStatus.FAILED)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();

        Map<String, Long> counts = new HashMap<>();
        rows.forEach(row -> counts.put((String) row[0], (Long) row[1]));
        return counts;
    }

    public long countLinkedOpens(NotificationCategory category, LocalDateTime start, LocalDateTime end) {
        return entityManager.createQuery(
                        "SELECT COUNT(o) FROM NotificationOpen o"
                                + " WHERE o.category = :category"
                                + " AND (o.notificationId IS NOT NULL OR o.scheduleId IS NOT NULL)"
                                + " AND o.openedAt >= :start AND o.openedAt < :end", Long.class)
                .setParameter("category", category)
                .setParameter("start", start)
                .setParameter("end", end)
                .getSingleResult();
    }

    public long countUnlinkedOpens(NotificationCategory category, LocalDateTime start, LocalDateTime end) {
        return entityManager.createQuery(
                        "SELECT COUNT(o) FROM NotificationOpen o"
                                + " WHERE o.category = :category"
                                + " AND o.notificationId IS NULL AND o.scheduleId IS NULL"
                                + " AND o.openedAt >= :start AND o.openedAt < :end", Long.class)
                .setParameter("category", category)
                .setParameter("start", start)
                .setParameter("end", end)
                .getSingleResult();
    }

    /**
     * 기간에 열린 회원별 발송 알림마다 알림 row 생성 시각과 첫 열림 시각을 구한다. 알림 하나당 한 건이다.
     * 실제 알림 row가 없거나 알림 수신 회원이 아닌 회원으로 기록된 열림은 제외한다.
     */
    public List<FirstOpen> findFirstOpens(NotificationCategory category, LocalDateTime start, LocalDateTime end) {
        return entityManager.createQuery(
                        "SELECT n.createdAt, MIN(o.openedAt)"
                                + " FROM NotificationOpen o, " + entityName(category) + " n"
                                + " WHERE o.notificationId = n.id AND " + OPEN_MEMBER_MATCHES_NOTIFICATION
                                + " AND o.category = :category"
                                + " AND o.openedAt >= :start AND o.openedAt < :end"
                                + " GROUP BY n.id, n.createdAt", Object[].class)
                .setParameter("category", category)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList()
                .stream()
                .map(row -> new FirstOpen((LocalDateTime) row[0], (LocalDateTime) row[1]))
                .toList();
    }

    /**
     * 토픽 발송 알림을 연 (scheduleId, memberId) 조합 수. memberId가 없는 열림은 스케줄마다 하나로 묶인다.
     * 실제 스케줄이 없는 열림은 제외하고, 조합을 애플리케이션에 올리지 않도록 DB에서 센다.
     */
    public long countDistinctScheduleMemberOpens(NotificationCategory category,
                                                 LocalDateTime start, LocalDateTime end) {
        return entityManager.createQuery(
                        "SELECT COUNT(DISTINCT " + SCHEDULE_MEMBER_KEY + ")"
                                + " FROM NotificationOpen o, EventNotificationSchedule s"
                                + " WHERE o.scheduleId = s.id AND o.category = :category"
                                + " AND o.openedAt >= :start AND o.openedAt < :end", Long.class)
                .setParameter("category", category)
                .setParameter("start", start)
                .setParameter("end", end)
                .getSingleResult();
    }

    /**
     * 발송일별 SENT 알림 수. key = 알림 row 생성일
     */
    public Map<LocalDate, Long> countSentBySendDate(NotificationCategory category,
                                                    LocalDateTime start, LocalDateTime end) {
        List<Object[]> rows = entityManager.createQuery(
                        "SELECT CAST(n.createdAt AS LocalDate), COUNT(n) FROM " + entityName(category) + " n"
                                + " WHERE n.status = :status AND n.createdAt >= :start AND n.createdAt < :end"
                                + " GROUP BY CAST(n.createdAt AS LocalDate)", Object[].class)
                .setParameter("status", NotificationStatus.SENT)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
        return toDateCounts(rows);
    }

    /**
     * 발송일별로, 그날 SENT가 됐지만 모든 기기가 알림을 꺼 둬 실제로는 보내지 않은 알림 수.
     * 기기별 발송 로그에 SUCCESS 없이 SKIPPED가 있는 SENT 알림이다. SENT는 성공한 기기가 있거나 모든 기기를
     * 건너뛴 경우에만 되므로, 이전 시도의 FAILED가 섞여 있어도 마지막 시도는 전 기기 스킵이다.
     * 기기별 발송 로그가 없는 알림(로그 도입 전 발송, 로그 저장 실패)은 보낸 것으로 본다.
     */
    public Map<LocalDate, Long> countSentToNoDeviceBySendDate(NotificationCategory category,
                                                             LocalDateTime start, LocalDateTime end) {
        List<Object[]> rows = entityManager.createQuery(
                        "SELECT CAST(n.createdAt AS LocalDate), COUNT(n) FROM " + entityName(category) + " n"
                                + " WHERE n.status = :status AND n.createdAt >= :start AND n.createdAt < :end"
                                + " AND n.id IN ("
                                + "   SELECT l.notificationId FROM NotificationDeviceSendLog l"
                                + "   WHERE l.category = :category AND l.sentAt >= :start"
                                + "   GROUP BY l.notificationId"
                                + "   HAVING SUM(CASE WHEN l.status = :success THEN 1 ELSE 0 END) = 0"
                                + "   AND SUM(CASE WHEN l.status = :skipped THEN 1 ELSE 0 END) > 0)"
                                + " GROUP BY CAST(n.createdAt AS LocalDate)", Object[].class)
                .setParameter("status", NotificationStatus.SENT)
                .setParameter("category", category)
                .setParameter("success", SendStatus.SUCCESS)
                .setParameter("skipped", SendStatus.SKIPPED)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
        return toDateCounts(rows);
    }

    /**
     * 발송일별로, 그날 보낸 SENT 알림 중 한 번이라도 열린 알림 수. 열림 시각은 기간에 제한하지 않는다.
     * 알림 수신 회원이 아닌 회원으로 기록된 열림은 세지 않는다.
     */
    public Map<LocalDate, Long> countOpenedNotificationsBySendDate(NotificationCategory category,
                                                                   LocalDateTime start, LocalDateTime end) {
        List<Object[]> rows = entityManager.createQuery(
                        "SELECT CAST(n.createdAt AS LocalDate), COUNT(DISTINCT n.id)"
                                + " FROM " + entityName(category) + " n, NotificationOpen o"
                                + " WHERE o.notificationId = n.id AND " + OPEN_MEMBER_MATCHES_NOTIFICATION
                                + " AND o.category = :category"
                                + " AND n.status = :status AND n.createdAt >= :start AND n.createdAt < :end"
                                + " GROUP BY CAST(n.createdAt AS LocalDate)", Object[].class)
                .setParameter("category", category)
                .setParameter("status", NotificationStatus.SENT)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
        return toDateCounts(rows);
    }

    /**
     * 토픽 발송 스케줄의 실제 발송일별로, 그 스케줄 알림을 연 (scheduleId, memberId) 조합 수.
     * memberId가 없는 열림은 스케줄마다 하나로 묶인다.
     */
    public Map<LocalDate, Long> countDistinctScheduleMemberOpensBySendDate(NotificationCategory category,
                                                                           LocalDateTime start,
                                                                           LocalDateTime end) {
        List<Object[]> rows = entityManager.createQuery(
                        "SELECT CAST(s.sentAt AS LocalDate), COUNT(DISTINCT " + SCHEDULE_MEMBER_KEY + ")"
                                + " FROM EventNotificationSchedule s, NotificationOpen o"
                                + " WHERE o.scheduleId = s.id AND o.category = :category"
                                + " AND s.sent = true AND s.sentAt >= :start AND s.sentAt < :end"
                                + " GROUP BY CAST(s.sentAt AS LocalDate)", Object[].class)
                .setParameter("category", category)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
        return toDateCounts(rows);
    }

    /**
     * 기간에 발송된 이벤트 스케줄의 발송 시점 수신 동의 회원 수를 발송일별로 더한다.
     * 값이 기록되기 전에 발송된 스케줄은 fallback(조회 시점 동의 회원 수)으로 대신한다.
     */
    public Map<LocalDate, Long> sumEventConsentingMembersBySendDate(LocalDateTime start, LocalDateTime end,
                                                                    long fallback) {
        List<Object[]> rows = entityManager.createQuery(
                        "SELECT CAST(s.sentAt AS LocalDate), s.consentingMemberCount FROM EventNotificationSchedule s"
                                + " WHERE s.sent = true AND s.sentAt >= :start AND s.sentAt < :end", Object[].class)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();

        Map<LocalDate, Long> sums = new HashMap<>();
        rows.forEach(row -> sums.merge((LocalDate) row[0],
                row[1] == null ? fallback : ((Integer) row[1]).longValue(), Long::sum));
        return sums;
    }

    public long countMembersWithToken() {
        return entityManager.createQuery("SELECT COUNT(DISTINCT t.memberId) FROM MemberFcmToken t", Long.class)
                .getSingleResult();
    }

    /**
     * OS 알림 권한별 기기 수. key는 true(허용) / false(거부) / null(미보고)
     */
    public Map<Boolean, Long> countDevicesByOsPermission() {
        List<Object[]> rows = entityManager.createQuery(
                        "SELECT t.osPermissionGranted, COUNT(t) FROM MemberFcmToken t"
                                + " GROUP BY t.osPermissionGranted", Object[].class)
                .getResultList();

        Map<Boolean, Long> counts = new HashMap<>();
        rows.forEach(row -> counts.put((Boolean) row[0], (Long) row[1]));
        return counts;
    }

    public Map<DevicePlatform, Long> countOpensByPlatform(LocalDateTime start, LocalDateTime end) {
        List<Object[]> rows = entityManager.createQuery(
                        "SELECT o.platform, COUNT(o) FROM NotificationOpen o"
                                + " WHERE o.openedAt >= :start AND o.openedAt < :end"
                                + " GROUP BY o.platform", Object[].class)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();

        Map<DevicePlatform, Long> counts = new EnumMap<>(DevicePlatform.class);
        rows.forEach(row -> counts.put((DevicePlatform) row[0], (Long) row[1]));
        return counts;
    }

    private Map<LocalDate, Long> toDateCounts(List<Object[]> rows) {
        Map<LocalDate, Long> counts = new HashMap<>();
        rows.forEach(row -> counts.put((LocalDate) row[0], (Long) row[1]));
        return counts;
    }

    private String entityName(NotificationCategory category) {
        String entityName = MEMBER_NOTIFICATION_ENTITIES.get(category);
        if (entityName == null) {
            throw new IllegalArgumentException("회원별 발송 카테고리가 아닙니다: " + category);
        }
        return entityName;
    }

    /**
     * 회원별 발송 알림 하나의 알림 row 생성 시각과 첫 열림 시각
     */
    public record FirstOpen(LocalDateTime createdAt, LocalDateTime firstOpenedAt) {
    }
}
