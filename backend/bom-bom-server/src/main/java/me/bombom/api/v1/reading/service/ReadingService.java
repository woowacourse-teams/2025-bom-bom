package me.bombom.api.v1.reading.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.bombom.api.v1.badge.domain.BadgeGrade;
import me.bombom.api.v1.badge.service.BadgeService;
import me.bombom.api.v1.bomi.domain.BomiLook;
import me.bombom.api.v1.bomi.service.BomiService;
import me.bombom.api.v1.common.ContinueReadingRankingScheduleProperties;
import me.bombom.api.v1.common.DiscordWebhookNotifier;
import me.bombom.api.v1.common.MonthlyRankingScheduleProperties;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorContextKeys;
import me.bombom.api.v1.common.exception.ErrorDetail;
import me.bombom.api.v1.common.holiday.repository.HolidayRepository;
import me.bombom.api.v1.common.util.DateUtils;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.repository.MemberRepository;
import me.bombom.api.v1.reading.domain.ContinueReadingRealtime;
import me.bombom.api.v1.reading.domain.ContinueReadingSnapshot;
import me.bombom.api.v1.reading.domain.LowestRankWithDifference;
import me.bombom.api.v1.reading.domain.MonthlyReadingRealtime;
import me.bombom.api.v1.reading.domain.MonthlyReadingSnapshot;
import me.bombom.api.v1.common.PreviousRanks;
import me.bombom.api.v1.reading.domain.ReadingRankingType;
import me.bombom.api.v1.reading.domain.ReadingSnapshotType;
import me.bombom.api.v1.reading.domain.TodayReading;
import me.bombom.api.v1.reading.domain.WeeklyReading;
import me.bombom.api.v1.reading.domain.YearlyReading;
import me.bombom.api.v1.reading.dto.ContinueReadingRankFlat;
import me.bombom.api.v1.reading.dto.MonthlyReadingRankFlat;
import me.bombom.api.v1.reading.dto.RankerInfo;
import me.bombom.api.v1.reading.dto.response.ContinueReadingRankResponse;
import me.bombom.api.v1.reading.dto.response.ContinueReadingRankingResponse;
import me.bombom.api.v1.reading.dto.response.MemberContinueReadingRankResponse;
import me.bombom.api.v1.reading.dto.response.MemberMonthlyReadingCountResponse;
import me.bombom.api.v1.reading.dto.response.MemberMonthlyReadingRankResponse;
import me.bombom.api.v1.reading.dto.response.MonthlyReadingRankResponse;
import me.bombom.api.v1.reading.dto.response.MonthlyReadingRankingResponse;
import me.bombom.api.v1.reading.dto.response.ReadingInformationResponse;
import me.bombom.api.v1.reading.dto.response.StreakShieldResponse;
import me.bombom.api.v1.reading.dto.response.WeeklyGoalCountResponse;
import me.bombom.api.v1.reading.event.ContinueReadingIncreasedEvent;
import me.bombom.api.v1.reading.repository.ContinueReadingRankHistoryRepository;
import me.bombom.api.v1.reading.repository.ContinueReadingRealtimeRepository;
import me.bombom.api.v1.reading.repository.ContinueReadingSnapshotRepository;
import me.bombom.api.v1.reading.repository.MemberReadTokenBucketRepository;
import me.bombom.api.v1.reading.repository.MonthlyReadingRankHistoryRepository;
import me.bombom.api.v1.reading.repository.MonthlyReadingRealtimeRepository;
import me.bombom.api.v1.reading.repository.MonthlyReadingSnapshotRepository;
import me.bombom.api.v1.reading.repository.TodayReadingRepository;
import me.bombom.api.v1.reading.repository.WeeklyReadingRepository;
import me.bombom.api.v1.reading.repository.YearlyReadingRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReadingService {

    private static final int LAST_MONTH_OFFSET = 1;

    private final ReadingSnapshotMetaService readingSnapshotMetaService;

    private final MemberRepository memberRepository;
    private final ContinueReadingRealtimeRepository continueReadingRepository;
    private final ContinueReadingSnapshotRepository continueReadingRankingSnapshotRepository;
    private final ContinueReadingRankHistoryRepository continueReadingRankHistoryRepository;
    private final TodayReadingRepository todayReadingRepository;
    private final WeeklyReadingRepository weeklyReadingRepository;
    private final MonthlyReadingSnapshotRepository monthlyReadingSnapshotRepository;
    private final MonthlyReadingRealtimeRepository monthlyReadingRealtimeRepository;
    private final MonthlyReadingRankHistoryRepository monthlyReadingRankHistoryRepository;
    private final YearlyReadingRepository yearlyReadingRepository;
    private final MemberReadTokenBucketRepository memberReadTokenBucketRepository;
    private final HolidayRepository holidayRepository;

    private final MonthlyRankingScheduleProperties scheduleProps;
    private final ContinueReadingRankingScheduleProperties continueReadingRankingScheduleProperties;
    private final BadgeService badgeService;
    private final BomiService bomiService;
    private final ContinueReadingShieldService continueReadingShieldService;
    private final ContinueReadingDailyResultService continueReadingDailyResultService;
    private final DailyReadingRankService dailyReadingRankService;
    private final DiscordWebhookNotifier discordWebhookNotifier;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final Clock clock;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void initializeReadingInformation(Long memberId) {
        ContinueReadingRealtime newContinueReadingRealtime = ContinueReadingRealtime.create(memberId);
        continueReadingRepository.save(newContinueReadingRealtime);
        continueReadingShieldService.initializeShield(memberId);

        continueReadingRankingSnapshotRepository.save(
            ContinueReadingSnapshot.create(
                memberId,
                0,
                computeLowestContinueReadingRankOrder()
            )
        );

        TodayReading newTodayReading = TodayReading.create(memberId);
        todayReadingRepository.save(newTodayReading);

        WeeklyReading newWeeklyReading = WeeklyReading.create(memberId);
        weeklyReadingRepository.save(newWeeklyReading);

        LowestRankWithDifference lowestRankWithDifference = computeLowestRankWithDifference();
        MonthlyReadingSnapshot newMonthlyReadingSnapshot = MonthlyReadingSnapshot.create(
            memberId,
            lowestRankWithDifference.rank(),
            lowestRankWithDifference.difference()
        );
        monthlyReadingSnapshotRepository.save(newMonthlyReadingSnapshot);

        MonthlyReadingRealtime monthlyReadingRealtime = MonthlyReadingRealtime.create(memberId);
        monthlyReadingRealtimeRepository.save(monthlyReadingRealtime);

        YearlyReading newYearlyReading = YearlyReading.create(memberId, LocalDate.now().getYear());
        yearlyReadingRepository.save(newYearlyReading);
    }

    @Transactional
    public void resetTodayReadingCount() {
        todayReadingRepository.bulkResetCurrentCount();
    }

    @Transactional
    public void resetWeeklyReadingCount() {
        weeklyReadingRepository.bulkResetCurrentCount();
    }

    @Transactional
    public void resetContinueReadingCount() {
        LocalDate targetDate = LocalDate.now(clock).minusDays(1);
        boolean nonWorkingDay = isNonWorkingDay(targetDate);
        recordDailyResults(targetDate, nonWorkingDay);
        if (nonWorkingDay) {
            return;
        }

        todayReadingRepository.findTotalNonZeroAndReadZero()
            .forEach(todayReading -> applyResetContinueReadingCount(todayReading, targetDate));
    }

    @Transactional
    public void migrateMonthlyCountToYearlyAndReset() {
        LocalDate lastMonth = getLastMonth();
        int targetYear = lastMonth.getYear();
        try {
            saveMonthlyRankHistories(lastMonth);

            // 1. 데이터가 없으면 바로 realtime 초기화
            long snapshotCount = monthlyReadingSnapshotRepository.count();
            if (snapshotCount == 0) {
                monthlyReadingRealtimeRepository.bulkResetAllCurrentCount();
                return;
            }

            // 2. 초기화 전에 랭킹 뱃지 발급
            List<RankerInfo> topRankers = monthlyReadingSnapshotRepository.findTopRankers(BadgeGrade.MAX_RANK_FOR_BADGE);
            badgeService.issueRankingBadges(topRankers, lastMonth);

            // 3. Stream으로 메모리 효율적 처리
            // forEach는 side effect가 있지만, 트랜잭션 내에서 DB 업데이트가 목적이므로 적절함
            monthlyReadingSnapshotRepository.findAll()
                .stream()
                .peek(snapshot -> log.debug("Processing member {}", snapshot.getMemberId()))
                .forEach(snapshot -> {
                    Long memberId = snapshot.getMemberId();
                    int monthlyCount = snapshot.getCurrentCount();

                    try {
                        int updatedRows = yearlyReadingRepository.bulkIncreaseMonthlyCountToYearly(memberId, monthlyCount, targetYear);
                        if (updatedRows == 0) {
                            YearlyReading yearlyReading = yearlyReadingRepository.findByMemberIdAndReadingYear(memberId,
                                    targetYear)
                                .orElseGet(() -> {
                                    YearlyReading newYearlyReading = YearlyReading.create(memberId, targetYear);
                                    return yearlyReadingRepository.save(newYearlyReading);
                                });
                            yearlyReading.increaseCurrentCount(monthlyCount);
                        }
                    } catch (Exception e) {
                        log.error("Failed to migrate monthly count for member {}: {}", memberId, e.getMessage(), e);
                        throw new RuntimeException("Migration failed for member " + memberId, e);
                    }
                });
            monthlyReadingSnapshotRepository.bulkResetAllCurrentCount();
            monthlyReadingRealtimeRepository.bulkResetAllCurrentCount();
        } catch (Exception e) {
            log.error("Critical error in monthly migration: {}", e.getMessage(), e);
            throw new CIllegalArgumentException(ErrorDetail.INTERNAL_SERVER_ERROR)
                .addContext(ErrorContextKeys.OPERATION, "migrateMonthlyCountToYearlyAndReset");
        }
    }

    private void saveMonthlyRankHistories(LocalDate period) {
        LocalDate periodStartDate = period.withDayOfMonth(1);
        monthlyReadingRankHistoryRepository.saveCurrentMonthlyRanking(
            periodStartDate
        );
        continueReadingRankHistoryRepository.saveCurrentContinueReadingRanking(
            periodStartDate
        );
    }

    @Transactional
    public WeeklyGoalCountResponse updateWeeklyGoalCount(Long memberId, Integer weeklyGoalCount) {
        Member member = memberRepository.findById(memberId)
            .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                .addContext(ErrorContextKeys.MEMBER_ID, memberId));
        WeeklyReading weeklyReading = weeklyReadingRepository.findByMemberId(member.getId())
            .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                .addContext(ErrorContextKeys.MEMBER_ID, member.getId())
                .addContext(ErrorContextKeys.ENTITY_TYPE, "WeeklyReading"));
        weeklyReading.updateGoalCount(weeklyGoalCount);
        return WeeklyGoalCountResponse.from(weeklyReading);
    }

    @Transactional
    public void updateReadingCount(Long memberId, boolean isTodayArticle) {
        if (isTodayArticle) {
            updateTodayReadingCount(memberId);
            updateWeeklyReadingCount(memberId);
        }
        updateContinueReadingCount(memberId);
        updateReadCount(memberId);
        updateMonthlyReadingCount(memberId);
    }

    @Transactional
    public void updateReadingCountForGuideMail(Long memberId, boolean isRegisterDay) {
        if (isRegisterDay) {
            updateContinueReadingCount(memberId);
            updateReadCount(memberId);
            updateTodayReadingCount(memberId);
            updateWeeklyReadingCount(memberId);
        }
        updateMonthlyReadingCount(memberId);
    }

    public ReadingInformationResponse getReadingInformation(Member member) {
        Long memberId = member.getId();
        ContinueReadingRealtime continueReading = continueReadingRepository.findByMemberId(memberId)
            .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                .addContext(ErrorContextKeys.MEMBER_ID, memberId)
                .addContext(ErrorContextKeys.ENTITY_TYPE, "ContinueReadingRealtime"));
        TodayReading todayReading = todayReadingRepository.findByMemberId(memberId)
            .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                .addContext(ErrorContextKeys.MEMBER_ID, memberId)
                .addContext(ErrorContextKeys.ENTITY_TYPE, "TodayReading"));
        WeeklyReading weeklyReading = weeklyReadingRepository.findByMemberId(memberId)
            .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                .addContext(ErrorContextKeys.MEMBER_ID, memberId)
                .addContext(ErrorContextKeys.ENTITY_TYPE, "WeeklyReading"));
        return ReadingInformationResponse.of(continueReading, todayReading, weeklyReading);
    }

    public MonthlyReadingRankingResponse getMonthlyReadingRank(int limit) {
        LocalDate lastMonth = getLastMonth();
        PreviousRanks previousRanks = dailyReadingRankService.getPreviousRanks(ReadingRankingType.MONTHLY);
        List<MonthlyReadingRankFlat> flatResults = monthlyReadingSnapshotRepository.findMonthlyRanking(
            limit,
            lastMonth.getYear(),
            lastMonth.getMonthValue(),
            previousRanks.rankedDate()
        );
        List<Long> memberIds = flatResults.stream()
            .map(MonthlyReadingRankFlat::memberId)
            .toList();
        Map<Long, BomiLook> bomiLooks = bomiService.findLooks(memberIds);
        List<MonthlyReadingRankResponse> monthlyRanking = MonthlyReadingRankResponse.of(
            flatResults,
            previousRanks,
            bomiLooks
        );
        LocalDateTime rankingUpdatedAt = readingSnapshotMetaService.getSnapshotAt(ReadingSnapshotType.MONTHLY);
        ZonedDateTime serverNow = getCurrentServerZoneDateTime(scheduleProps.zoneId());
        ZonedDateTime nextRefreshAt = requireNextRankingRefresh(serverNow, scheduleProps.cronExpression());
        return MonthlyReadingRankingResponse.of(
            rankingUpdatedAt,
            nextRefreshAt.toLocalDateTime(),
            serverNow.toLocalDateTime(),
            monthlyRanking
        );
    }

    public MemberMonthlyReadingRankResponse getMemberMonthlyReadingRank(Member member) {
        LocalDate lastMonth = getLastMonth();
        MonthlyReadingRankFlat flat = monthlyReadingSnapshotRepository.findMemberRanking(
            member.getId(),
            lastMonth.getYear(),
            lastMonth.getMonthValue()
        );
        if (flat == null) {
            throw new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                .addContext(ErrorContextKeys.MEMBER_ID, member.getId())
                .addContext(ErrorContextKeys.ENTITY_TYPE, "MonthlyReadingSnapshot");
        }
        return MemberMonthlyReadingRankResponse.from(flat);
    }

    public ContinueReadingRankingResponse getContinueReadingRank(int limit) {
        LocalDate lastMonth = getLastMonth();
        PreviousRanks previousRanks = dailyReadingRankService.getPreviousRanks(ReadingRankingType.CONTINUE);
        List<ContinueReadingRankFlat> flatResults = continueReadingRankingSnapshotRepository.findContinueReadingRanking(
            limit,
            lastMonth.getYear(),
            lastMonth.getMonthValue(),
            previousRanks.rankedDate()
        );
        List<Long> memberIds = flatResults.stream()
            .map(ContinueReadingRankFlat::memberId)
            .toList();
        Map<Long, BomiLook> bomiLooks = bomiService.findLooks(memberIds);
        List<ContinueReadingRankResponse> ranking = ContinueReadingRankResponse.of(flatResults, previousRanks, bomiLooks);
        LocalDateTime rankingUpdatedAt = readingSnapshotMetaService.getSnapshotAt(ReadingSnapshotType.CONTINUE);
        ZonedDateTime serverNow = getCurrentServerZoneDateTime(
            continueReadingRankingScheduleProperties.zoneId()
        );
        ZonedDateTime nextRefreshAt = requireNextRankingRefresh(
            serverNow,
            continueReadingRankingScheduleProperties.cronExpression()
        );
        return ContinueReadingRankingResponse.of(
            rankingUpdatedAt,
            nextRefreshAt.toLocalDateTime(),
            serverNow.toLocalDateTime(),
            ranking
        );
    }

    public MemberContinueReadingRankResponse getMemberContinueReadingRank(Member member) {
        LocalDate lastMonth = getLastMonth();
        return continueReadingRankingSnapshotRepository.findMemberContinueReadingRanking(
                member.getId(),
                lastMonth.getYear(),
                lastMonth.getMonthValue()
            ).map(flat -> {
                StreakShieldResponse streakShield = continueReadingShieldService.getStreakShield(member.getId());
                return MemberContinueReadingRankResponse.of(flat, streakShield);
            })
            .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                .addContext(ErrorContextKeys.MEMBER_ID, member.getId())
                .addContext(ErrorContextKeys.ENTITY_TYPE, "ContinueReadingSnapshot"));
    }

    public MemberMonthlyReadingCountResponse getMemberMonthlyReadingCount(Member member) {
        MonthlyReadingRealtime monthlyReadingRealtime = monthlyReadingRealtimeRepository.findByMemberId(member.getId())
            .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                .addContext(ErrorContextKeys.MEMBER_ID, member.getId())
                .addContext(ErrorContextKeys.ENTITY_TYPE, "MonthlyReadingRealtime")
                .addContext(ErrorContextKeys.OPERATION, "getMemberMonthlyReadingCount"));
        return MemberMonthlyReadingCountResponse.from(monthlyReadingRealtime.getCurrentCount());
    }

    @Transactional
    public void updateMonthlyRanking() {
        try {
            log.info("Starting monthly ranking update");
            monthlyReadingSnapshotRepository.bulkUpdateMonthlyRanking();
            readingSnapshotMetaService.updateSnapshotAt(ReadingSnapshotType.MONTHLY);
            log.info("Monthly ranking update completed successfully");
        } catch (Exception e) {
            log.error("Failed to update monthly ranking: {}", e.getMessage(), e);
            throw new CIllegalArgumentException(ErrorDetail.INTERNAL_SERVER_ERROR)
                .addContext(ErrorContextKeys.OPERATION, "updateMonthlyRanking");
        }
    }

    @Transactional
    public void updateContinueReadingRankingSnapshot() {
        try {
            log.info("연속 읽기 랭킹 스냅샷 업데이트를 시작합니다.");
            rebuildContinueReadingRankingSnapshot();
            log.info("연속 읽기 랭킹 스냅샷 업데이트가 완료되었습니다.");
        } catch (Exception e) {
            log.error("연속 읽기 랭킹 스냅샷 업데이트에 실패했습니다. message={}", e.getMessage(), e);
            throw new CIllegalArgumentException(ErrorDetail.INTERNAL_SERVER_ERROR)
                .addContext(ErrorContextKeys.OPERATION, "updateContinueReadingRankingSnapshot");
        }
    }

    // TODO: 실패한 작업부터 재실행 로직 필요
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void deleteAllByMemberId(Long memberId) {
        continueReadingRepository.deleteByMemberId(memberId);
        continueReadingRankingSnapshotRepository.deleteByMemberId(memberId);
        todayReadingRepository.deleteByMemberId(memberId);
        weeklyReadingRepository.deleteByMemberId(memberId);
        monthlyReadingSnapshotRepository.deleteByMemberId(memberId);
        monthlyReadingRealtimeRepository.deleteByMemberId(memberId);
        yearlyReadingRepository.bulkDeleteByMemberId(memberId);
        continueReadingRankHistoryRepository.bulkDeleteAllByMemberId(memberId);
        monthlyReadingRankHistoryRepository.bulkDeleteAllByMemberId(memberId);
        memberReadTokenBucketRepository.bulkDeleteAllByMemberId(memberId);
        continueReadingShieldService.deleteByMemberId(memberId);
        continueReadingDailyResultService.deleteByMemberId(memberId);
        dailyReadingRankService.deleteByMemberId(memberId);
    }

    private LocalDate getLastMonth() {
        return LocalDate.now(clock).minusMonths(LAST_MONTH_OFFSET);
    }

    private ZonedDateTime getCurrentServerZoneDateTime(ZoneId zoneId) {
        return ZonedDateTime.now(zoneId);
    }

    private ZonedDateTime requireNextRankingRefresh(ZonedDateTime serverNow, CronExpression cronExpression) {
        ZonedDateTime nextRefreshAt = cronExpression.next(serverNow);
        if (nextRefreshAt == null) {
            log.error(
                "다음 랭킹 갱신 시간을 계산할 수 없습니다. application.yml의 ranking 스케줄 설정을 확인하세요. serverNow={}",
                serverNow
            );
            throw new IllegalStateException("nextRefreshAt : 다음 랭킹 갱신 시간이 존재하지 않습니다.");
        }
        return nextRefreshAt;
    }

    private void rebuildContinueReadingRankingSnapshot() {
        continueReadingRankingSnapshotRepository.bulkUpdateContinueReadingRankingSnapshot();
        readingSnapshotMetaService.updateSnapshotAt(ReadingSnapshotType.CONTINUE);
    }

    private LowestRankWithDifference computeLowestRankWithDifference() {
        MonthlyReadingSnapshot lowestRankMonthlyReadingSnapshot = monthlyReadingSnapshotRepository.findTopByOrderByRankOrderDesc();
        if (lowestRankMonthlyReadingSnapshot.getCurrentCount() == 0) {
            return LowestRankWithDifference.of(
                lowestRankMonthlyReadingSnapshot.getRankOrder(),
                lowestRankMonthlyReadingSnapshot.getNextRankDifference()
            );
        }
        return LowestRankWithDifference.of(
            lowestRankMonthlyReadingSnapshot.getRankOrder() + 1,
            lowestRankMonthlyReadingSnapshot.getCurrentCount()
        );
    }

    private long computeLowestContinueReadingRankOrder() {
        if (continueReadingRankingSnapshotRepository.count() == 0) {
            return 1L;
        }
        ContinueReadingSnapshot lowestRankContinueReadingSnapshot =
            continueReadingRankingSnapshotRepository.findTopByOrderByRankOrderDesc();
        if (lowestRankContinueReadingSnapshot.getDayCount() == 0) {
            return lowestRankContinueReadingSnapshot.getRankOrder();
        }
        return lowestRankContinueReadingSnapshot.getRankOrder() + 1;
    }

    private void applyResetContinueReadingCount(TodayReading todayReading, LocalDate targetDate) {
        Long memberId = todayReading.getMemberId();
        ContinueReadingRealtime continueReading = continueReadingRepository.findByMemberId(memberId)
            .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                .addContext(ErrorContextKeys.MEMBER_ID, memberId)
                .addContext(ErrorContextKeys.ENTITY_TYPE, "ContinueReadingRealtime")
                .addContext(ErrorContextKeys.OPERATION, "applyResetContinueReadingCount"));
        if (!continueReading.hasActiveStreak()) {
            return;
        }
        if (continueReadingShieldService.useShield(memberId, targetDate)) {
            return;
        }
        continueReading.resetDayCount();
    }

    /**
     * 일별 결과 기록은 화면 표시용이라, 실패해도 연속 읽기 초기화와 today_reading 초기화는 계속 진행한다.
     */
    private void recordDailyResults(LocalDate targetDate, boolean nonWorkingDay) {
        try {
            continueReadingDailyResultService.recordDailyResults(targetDate, nonWorkingDay);
        } catch (Exception e) {
            log.error("연속 읽기 일별 결과 기록에 실패했습니다. 초기화는 계속합니다. targetDate={}", targetDate, e);
            notifyDailyResultRecordError(targetDate, e);
        }
    }

    private void notifyDailyResultRecordError(LocalDate targetDate, Exception exception) {
        try {
            discordWebhookNotifier.sendDailyResultRecordErrorNotification(targetDate, exception);
        } catch (Exception e) {
            log.error("연속 읽기 일별 결과 기록 실패 알림 전송에 실패했습니다. targetDate={}", targetDate, e);
        }
    }

    private boolean isNonWorkingDay(LocalDate date) {
        return DateUtils.isWeekend(date) || holidayRepository.existsByDate(date);
    }

    private void updateContinueReadingCount(Long memberId) {
        TodayReading todayReading = todayReadingRepository.findByMemberId(memberId)
            .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                .addContext(ErrorContextKeys.MEMBER_ID, memberId)
                .addContext(ErrorContextKeys.ENTITY_TYPE, "TodayReading")
                .addContext(ErrorContextKeys.OPERATION, "updateContinueReadingCount"));
        ContinueReadingRealtime continueReading = continueReadingRepository.findByMemberId(memberId)
            .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                .addContext(ErrorContextKeys.MEMBER_ID, memberId)
                .addContext(ErrorContextKeys.ENTITY_TYPE, "ContinueReadingRealtime")
                .addContext(ErrorContextKeys.OPERATION, "updateContinueReadingCount"));
        if (canIncreaseContinueReadingCount(todayReading)) {
            continueReading.increaseDayCount();
            applicationEventPublisher.publishEvent(
                new ContinueReadingIncreasedEvent(memberId, continueReading.getDayCount())
            );
        }
    }

    private void updateTodayReadingCount(Long memberId) {
        TodayReading todayReading = todayReadingRepository.findByMemberId(memberId)
            .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                .addContext(ErrorContextKeys.MEMBER_ID, memberId)
                .addContext(ErrorContextKeys.ENTITY_TYPE, "TodayReading")
                .addContext(ErrorContextKeys.OPERATION, "updateTodayReadingCount"));
        todayReading.increaseCurrentCount();
    }

    private void updateReadCount(Long memberId) {
        TodayReading todayReading = todayReadingRepository.findByMemberId(memberId)
            .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                .addContext(ErrorContextKeys.MEMBER_ID, memberId)
                .addContext(ErrorContextKeys.ENTITY_TYPE, "TodayReading")
                .addContext(ErrorContextKeys.OPERATION, "updateReadCount"));
        todayReading.increaseReadCount();
    }

    private void updateWeeklyReadingCount(Long memberId) {
        WeeklyReading weeklyReading = weeklyReadingRepository.findByMemberId(memberId)
            .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                .addContext(ErrorContextKeys.MEMBER_ID, memberId)
                .addContext(ErrorContextKeys.ENTITY_TYPE, "WeeklyReading")
                .addContext(ErrorContextKeys.OPERATION, "updateWeeklyReadingCount"));
        weeklyReading.increaseCurrentCount();
    }

    private void updateMonthlyReadingCount(Long memberId) {
        MonthlyReadingRealtime monthlyReadingRealtime = monthlyReadingRealtimeRepository.findByMemberId(memberId)
            .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                .addContext(ErrorContextKeys.MEMBER_ID, memberId)
                .addContext(ErrorContextKeys.ENTITY_TYPE, "MonthlyReadingRealtime")
                .addContext(ErrorContextKeys.OPERATION, "updateMonthlyReadingCount"));
        monthlyReadingRealtime.increaseCurrentCount();
    }

    private boolean canIncreaseContinueReadingCount(TodayReading todayReading) {
        return todayReading.getReadCount() == 0;
    }

}
