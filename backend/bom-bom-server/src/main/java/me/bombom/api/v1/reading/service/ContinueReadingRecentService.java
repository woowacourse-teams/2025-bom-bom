package me.bombom.api.v1.reading.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.article.repository.ArticleReadHistoryRepository;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorContextKeys;
import me.bombom.api.v1.common.exception.ErrorDetail;
import me.bombom.api.v1.common.holiday.domain.Holiday;
import me.bombom.api.v1.common.holiday.repository.HolidayRepository;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.reading.config.ContinueReadingDailyResultProperties;
import me.bombom.api.v1.reading.domain.ContinueReadingDailyResult;
import me.bombom.api.v1.reading.domain.ContinueReadingDailyResultType;
import me.bombom.api.v1.reading.domain.RecentStreakDays;
import me.bombom.api.v1.reading.domain.StreakPeriod;
import me.bombom.api.v1.reading.dto.response.RecentContinueReadingResponse;
import me.bombom.api.v1.reading.dto.response.StreakShieldResponse;
import me.bombom.api.v1.reading.repository.ContinueReadingRealtimeRepository;
import me.bombom.api.v1.reading.repository.TodayReadingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 투데이 화면 연속 읽기 바를 위한 최근 N일 연속 읽기 기록 조회.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContinueReadingRecentService {

    private final ContinueReadingRealtimeRepository continueReadingRealtimeRepository;
    private final TodayReadingRepository todayReadingRepository;
    private final ArticleReadHistoryRepository articleReadHistoryRepository;
    private final HolidayRepository holidayRepository;
    private final ContinueReadingShieldService continueReadingShieldService;
    private final ContinueReadingDailyResultService continueReadingDailyResultService;
    private final ContinueReadingDailyResultProperties continueReadingDailyResultProperties;
    private final Clock clock;

    public RecentContinueReadingResponse getRecentContinueReading(Member member, int days) {
        Long memberId = member.getId();
        StreakPeriod period = StreakPeriod.recent(LocalDate.now(clock), days);

        int dayCount = findDayCount(memberId);
        StreakShieldResponse streakShield = continueReadingShieldService.getStreakShield(memberId);
        RecentStreakDays recentStreakDays = createRecentStreakDays(member, period);

        return RecentContinueReadingResponse.of(dayCount, streakShield, recentStreakDays.days());
    }

    private RecentStreakDays createRecentStreakDays(Member member, StreakPeriod period) {
        Long memberId = member.getId();
        List<ContinueReadingDailyResult> dailyResults = continueReadingDailyResultService.findResults(
                memberId,
                period.startDate(),
                period.endDate()
        );
        return new RecentStreakDays(
                period,
                member.getCreatedAt().toLocalDate(),
                findReadDates(memberId, period, dailyResults),
                datesOf(dailyResults, ContinueReadingDailyResultType.NO_ARTICLE),
                continueReadingShieldService.findUsedDates(memberId, period.startDate(), period.endDate()),
                findHolidays(period)
        );
    }

    /**
     * 읽은 날을 정한다. 0시 배치가 READ로 기록하는 기준(연속 읽기에 반영된 읽기)과 같게 본다.
     * - 지난 날: 0시에 연속 읽기 판정과 함께 기록한 READ (가이드 메일 읽기 포함, 읽기 제한에 걸린 읽기 제외)
     * - 오늘: today_reading.read_count > 0. 0시 배치가 READ로 기록하는 조건과 같다.
     *   읽기 반영은 비동기라 방금 읽은 글은 반영이 끝난 뒤에 READ로 보인다.
     * - 기록 시작일 전 날: 기록이 없으므로 읽은 기록(article_read_history)으로 대신 판정
     */
    private Set<LocalDate> findReadDates(
            Long memberId,
            StreakPeriod period,
            List<ContinueReadingDailyResult> dailyResults
    ) {
        Set<LocalDate> readDates = new HashSet<>(datesOf(dailyResults, ContinueReadingDailyResultType.READ));
        readDates.addAll(findReadDatesBeforeRecordStart(memberId, period));
        if (hasReadToday(memberId)) {
            readDates.add(period.endDate());
        }
        return readDates;
    }

    /**
     * 기록 시작일 전의 지난 날만 읽은 기록으로 판정한다. 조회 기간이 모두 기록 시작일 이후면 조회하지 않는다.
     */
    private List<LocalDate> findReadDatesBeforeRecordStart(Long memberId, StreakPeriod period) {
        LocalDate recordStartDate = continueReadingDailyResultProperties.recordStartDate();
        LocalDate today = period.endDate();
        LocalDate endExclusiveDate = recordStartDate.isBefore(today) ? recordStartDate : today;
        if (!period.startDate().isBefore(endExclusiveDate)) {
            return List.of();
        }
        return articleReadHistoryRepository.findReadDates(
                memberId,
                period.startInclusive(),
                endExclusiveDate.atStartOfDay()
        );
    }

    private boolean hasReadToday(Long memberId) {
        return todayReadingRepository.findByMemberId(memberId)
                .map(todayReading -> todayReading.getReadCount() > 0)
                .orElse(false);
    }

    private Set<LocalDate> datesOf(List<ContinueReadingDailyResult> dailyResults, ContinueReadingDailyResultType type) {
        return dailyResults.stream()
                .filter(dailyResult -> dailyResult.getResult() == type)
                .map(ContinueReadingDailyResult::getResultDate)
                .collect(Collectors.toSet());
    }

    private Set<LocalDate> findHolidays(StreakPeriod period) {
        return holidayRepository.findAllByDateBetween(period.startDate(), period.endDate())
                .stream()
                .map(Holiday::getDate)
                .collect(Collectors.toSet());
    }

    private int findDayCount(Long memberId) {
        return continueReadingRealtimeRepository.findByMemberId(memberId)
                .orElseThrow(() -> entityNotFound(memberId, "ContinueReadingRealtime"))
                .getDayCount();
    }

    private CIllegalArgumentException entityNotFound(Long memberId, String entityType) {
        return new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                .addContext(ErrorContextKeys.MEMBER_ID, memberId)
                .addContext(ErrorContextKeys.ENTITY_TYPE, entityType);
    }
}
