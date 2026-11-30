package news.bombom.notification.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import news.bombom.notification.domain.DevicePlatform;
import news.bombom.notification.domain.NotificationCategory;
import news.bombom.notification.domain.NotificationStatus;
import news.bombom.notification.domain.SendResult.SendStatus;
import news.bombom.notification.dto.response.stats.CategoryStatsResponse;
import news.bombom.notification.dto.response.stats.CategoryStatsResponse.DeliveryMode;
import news.bombom.notification.dto.response.stats.CategoryStatsResponse.DeviceSendsResponse;
import news.bombom.notification.dto.response.stats.CategoryStatsResponse.FailureReasonResponse;
import news.bombom.notification.dto.response.stats.CategoryStatsResponse.FailureReasonUnit;
import news.bombom.notification.dto.response.stats.CategoryStatsResponse.OpensResponse;
import news.bombom.notification.dto.response.stats.DailyStatsResponse;
import news.bombom.notification.dto.response.stats.NotificationStatsResponse;
import news.bombom.notification.dto.response.stats.PlatformOpenCountResponse;
import news.bombom.notification.dto.response.stats.ReachResponse;
import news.bombom.notification.repository.MemberNotificationSettingRepository;
import news.bombom.notification.repository.NotificationStatsQueryRepository;
import news.bombom.notification.repository.NotificationStatsQueryRepository.FirstOpen;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * 어드민 알림 지표 집계. 날짜는 Asia/Seoul 기준이며 from·to를 모두 포함한다.
 * 발송·기기 로그는 발송 시각, 열림은 열림 시각 기준으로 기간에 귀속한다.
 * 단, 일별 추이(daily)는 열림을 발송일에 귀속하는 발송일 코호트로 센다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationStatsService {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    private static final long MAX_PERIOD_DAYS = 90;
    private static final String UNKNOWN_ERROR_CODE = "UNKNOWN";
    private static final Comparator<FailureReasonResponse> FAILURE_REASON_ORDER =
            Comparator.comparing(FailureReasonResponse::unit)
                    .thenComparing(Comparator.comparingLong(FailureReasonResponse::count).reversed());

    private final NotificationStatsQueryRepository statsQueryRepository;
    private final MemberNotificationSettingRepository settingRepository;

    public NotificationStatsResponse getStats(LocalDate from, LocalDate to) {
        validatePeriod(from, to);
        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.plusDays(1).atStartOfDay();

        Map<NotificationCategory, CohortCounts> cohorts = getCohortCounts(start, end);
        List<CategoryStatsResponse> categories = Arrays.stream(NotificationCategory.values())
                .map(category -> category.isUseTopic()
                        ? getTopicCategoryStats(category, cohorts.get(category), start, end)
                        : getMemberCategoryStats(category, cohorts.get(category), start, end))
                .toList();

        return new NotificationStatsResponse(
                OffsetDateTime.now(SEOUL),
                from,
                to,
                categories,
                getReach(),
                getOpensByPlatform(start, end),
                getDaily(from, to, cohorts)
        );
    }

    private void validatePeriod(LocalDate from, LocalDate to) {
        if (to.isBefore(from)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "to는 from보다 이전일 수 없습니다.");
        }
        if (ChronoUnit.DAYS.between(from, to) + 1 > MAX_PERIOD_DAYS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "조회 기간은 최대 " + MAX_PERIOD_DAYS + "일입니다.");
        }
    }

    private CategoryStatsResponse getMemberCategoryStats(NotificationCategory category, CohortCounts cohort,
                                                         LocalDateTime start, LocalDateTime end) {
        Map<NotificationStatus, Long> statusCounts = getStatusCounts(category, start, end);
        List<FirstOpen> firstOpens = statsQueryRepository.findFirstOpens(category, start, end);
        long uniqueLinked = firstOpens.size();
        long openedOfSent = cohort.openedTotal();
        Map<SendStatus, Long> deviceSends = statsQueryRepository.countDeviceSendsByStatus(category, start, end);

        return new CategoryStatsResponse(
                category,
                DeliveryMode.MEMBER,
                statusCounts,
                getFailureReasons(category, start, end),
                new DeviceSendsResponse(
                        deviceSends.getOrDefault(SendStatus.SUCCESS, 0L),
                        deviceSends.getOrDefault(SendStatus.FAILED, 0L)),
                new OpensResponse(
                        statsQueryRepository.countLinkedOpens(category, start, end),
                        uniqueLinked,
                        statsQueryRepository.countUnlinkedOpens(category, start, end)),
                openedOfSent,
                divide(openedOfSent, cohort.sentTotal()),
                getMedianSecondsToOpen(firstOpens),
                settingRepository.countConsentingMembers(category),
                null,
                cohort.sentToNoDeviceTotal()
        );
    }

    private CategoryStatsResponse getTopicCategoryStats(NotificationCategory category, CohortCounts cohort,
                                                        LocalDateTime start, LocalDateTime end) {
        long uniqueLinked = statsQueryRepository.countDistinctScheduleMemberOpens(category, start, end);
        long openedOfSent = cohort.openedTotal();
        long estimatedRecipients = cohort.recipientsTotal();

        return new CategoryStatsResponse(
                category,
                DeliveryMode.TOPIC,
                null,
                List.of(),
                null,
                new OpensResponse(
                        statsQueryRepository.countLinkedOpens(category, start, end),
                        uniqueLinked,
                        statsQueryRepository.countUnlinkedOpens(category, start, end)),
                openedOfSent,
                divide(openedOfSent, estimatedRecipients),
                null,
                settingRepository.countConsentingMembers(category),
                estimatedRecipients,
                null
        );
    }

    private Map<NotificationStatus, Long> getStatusCounts(NotificationCategory category,
                                                          LocalDateTime start, LocalDateTime end) {
        Map<NotificationStatus, Long> counted = statsQueryRepository.countByStatus(category, start, end);
        Map<NotificationStatus, Long> statusCounts = new LinkedHashMap<>();
        for (NotificationStatus status : NotificationStatus.values()) {
            statusCounts.put(status, counted.getOrDefault(status, 0L));
        }
        if (category == NotificationCategory.ARTICLE) {
            statusCounts.merge(NotificationStatus.DEAD,
                    statsQueryRepository.countMovedArticleFailures(start, end), Long::sum);
        }
        return statusCounts;
    }

    /**
     * 알림 건수로 세는 사유(토큰 없음)와 기기별 발송 시도 수로 세는 FCM 에러 코드를 단위를 붙여 함께 내려준다.
     * 단위가 다른 숫자끼리 섞여 정렬되지 않도록 단위별로 묶은 뒤 많은 순으로 정렬한다.
     */
    private List<FailureReasonResponse> getFailureReasons(NotificationCategory category,
                                                          LocalDateTime start, LocalDateTime end) {
        List<FailureReasonResponse> reasons = new ArrayList<>();

        long noToken = statsQueryRepository.countByLastError(
                category, NotificationProcessingService.NO_TOKEN_ERROR, start, end);
        if (category == NotificationCategory.ARTICLE) {
            noToken += statsQueryRepository.countMovedArticleFailuresByLastError(
                    NotificationProcessingService.NO_TOKEN_ERROR, start, end);
        }
        if (noToken > 0) {
            reasons.add(new FailureReasonResponse(
                    NotificationProcessingService.NO_TOKEN_ERROR, noToken, FailureReasonUnit.NOTIFICATION));
        }

        statsQueryRepository.countDeviceFailuresByErrorCode(category, start, end)
                .forEach((errorCode, count) -> reasons.add(new FailureReasonResponse(
                        Objects.requireNonNullElse(errorCode, UNKNOWN_ERROR_CODE),
                        count,
                        FailureReasonUnit.DEVICE_ATTEMPT)));

        reasons.sort(FAILURE_REASON_ORDER);
        return reasons;
    }

    /**
     * 알림 row 생성 시각부터 첫 열림까지 걸린 시간의 중앙값(초). 짝수 개면 낮은 쪽 중앙값을 쓴다.
     */
    private Long getMedianSecondsToOpen(List<FirstOpen> firstOpens) {
        if (firstOpens.isEmpty()) {
            return null;
        }
        List<Long> seconds = firstOpens.stream()
                .map(firstOpen -> Math.max(0,
                        Duration.between(firstOpen.createdAt(), firstOpen.firstOpenedAt()).getSeconds()))
                .sorted()
                .toList();
        return seconds.get((seconds.size() - 1) / 2);
    }

    private ReachResponse getReach() {
        Map<Boolean, Long> devicesByOsPermission = statsQueryRepository.countDevicesByOsPermission();
        long devicesWithToken = devicesByOsPermission.values().stream().mapToLong(Long::longValue).sum();

        return new ReachResponse(
                statsQueryRepository.countMembersWithToken(),
                devicesWithToken,
                devicesByOsPermission.getOrDefault(Boolean.TRUE, 0L),
                devicesByOsPermission.getOrDefault(Boolean.FALSE, 0L),
                devicesByOsPermission.getOrDefault(null, 0L)
        );
    }

    private List<PlatformOpenCountResponse> getOpensByPlatform(LocalDateTime start, LocalDateTime end) {
        Map<DevicePlatform, Long> counts = statsQueryRepository.countOpensByPlatform(start, end);
        return Arrays.stream(DevicePlatform.values())
                .map(platform -> new PlatformOpenCountResponse(platform, counts.getOrDefault(platform, 0L)))
                .toList();
    }

    /**
     * 발송일 코호트 집계. 열림은 열린 날짜가 아니라 발송일에 귀속하고, 실제 발송 건과 이어진 열림만 센다.
     * 카테고리 열림률과 일별 추이가 같은 값을 쓰도록 한 번만 조회한다.
     */
    private Map<NotificationCategory, CohortCounts> getCohortCounts(LocalDateTime start, LocalDateTime end) {
        Map<NotificationCategory, CohortCounts> cohorts = new LinkedHashMap<>();
        for (NotificationCategory category : NotificationCategory.values()) {
            CohortCounts cohort = category.isUseTopic()
                    ? getTopicCohortCounts(category, start, end)
                    : getMemberCohortCounts(category, start, end);
            cohorts.put(category, cohort);
        }
        return cohorts;
    }

    private CohortCounts getTopicCohortCounts(NotificationCategory category, LocalDateTime start, LocalDateTime end) {
        return new CohortCounts(
                Map.of(),
                Map.of(),
                statsQueryRepository.countDistinctScheduleMemberOpensBySendDate(category, start, end),
                statsQueryRepository.sumEventConsentingMembersBySendDate(
                        start, end, settingRepository.countConsentingMembers(category)));
    }

    /**
     * 모든 기기가 알림을 꺼 둬 SENT로만 처리된 알림은 실제로 도착하지 않았으므로 발송 수(열림률 분모)에서 뺀다.
     */
    private CohortCounts getMemberCohortCounts(NotificationCategory category, LocalDateTime start, LocalDateTime end) {
        Map<LocalDate, Long> sentToNoDevice = statsQueryRepository.countSentToNoDeviceBySendDate(category, start, end);
        Map<LocalDate, Long> sent = new HashMap<>(statsQueryRepository.countSentBySendDate(category, start, end));
        sentToNoDevice.forEach((date, count) -> sent.merge(date, -count, Long::sum));
        return new CohortCounts(
                sent,
                sentToNoDevice,
                statsQueryRepository.countOpenedNotificationsBySendDate(category, start, end),
                Map.of());
    }

    /**
     * 기간의 모든 날짜 × 모든 카테고리를 빠짐없이 채운다.
     */
    private List<DailyStatsResponse> getDaily(LocalDate from, LocalDate to,
                                              Map<NotificationCategory, CohortCounts> cohorts) {
        List<DailyStatsResponse> daily = new ArrayList<>();
        for (LocalDate date = from; !date.isAfter(to); date = date.plusDays(1)) {
            for (NotificationCategory category : NotificationCategory.values()) {
                CohortCounts cohort = cohorts.get(category);
                Long sent = category.isUseTopic() ? null : cohort.sent().getOrDefault(date, 0L);
                Long skippedAllDevices = category.isUseTopic() ? null : cohort.sentToNoDevice().getOrDefault(date, 0L);
                Long estimatedRecipients = category.isUseTopic()
                        ? cohort.recipients().getOrDefault(date, 0L)
                        : null;
                daily.add(new DailyStatsResponse(date, category, sent,
                        cohort.opened().getOrDefault(date, 0L), estimatedRecipients, skippedAllDevices));
            }
        }
        return daily;
    }

    /**
     * 발송일별 수치. sent(전 기기 스킵을 뺀 발송 수)와 sentToNoDevice(전 기기 스킵 수)는 회원별 발송,
     * recipients(발송 시점 수신 동의 회원 수)는 토픽 발송만 채운다.
     */
    private record CohortCounts(Map<LocalDate, Long> sent,
                                Map<LocalDate, Long> sentToNoDevice,
                                Map<LocalDate, Long> opened,
                                Map<LocalDate, Long> recipients) {

        long sentTotal() {
            return sum(sent);
        }

        long sentToNoDeviceTotal() {
            return sum(sentToNoDevice);
        }

        long openedTotal() {
            return sum(opened);
        }

        long recipientsTotal() {
            return sum(recipients);
        }

        private static long sum(Map<LocalDate, Long> countsByDate) {
            return countsByDate.values().stream().mapToLong(Long::longValue).sum();
        }
    }

    private Double divide(long numerator, Long denominator) {
        if (denominator == null || denominator == 0) {
            return null;
        }
        return (double) numerator / denominator;
    }
}
