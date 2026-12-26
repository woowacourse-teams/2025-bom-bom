package me.bombom.api.v1.reading.controller;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.common.resolver.LoginMember;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.reading.dto.response.MemberMonthlyReadingCountResponse;
import me.bombom.api.v1.reading.dto.response.MemberMonthlyReadingRankResponse;
import me.bombom.api.v1.reading.dto.response.MonthlyReadingRankingResponse;
import me.bombom.api.v1.reading.dto.response.ReadingInformationResponse;
import me.bombom.api.v1.reading.domain.StreakPeriod;
import me.bombom.api.v1.reading.dto.response.RecentContinueReadingResponse;
import me.bombom.api.v1.reading.dto.response.ContinueReadingRankingResponse;
import me.bombom.api.v1.reading.dto.response.MemberContinueReadingRankResponse;
import me.bombom.api.v1.reading.dto.response.RookieReadingRankingResponse;
import me.bombom.api.v1.reading.dto.response.WeeklyGoalCountResponse;
import me.bombom.api.v1.reading.dto.response.YearlyReadingRankingResponse;
import me.bombom.api.v1.reading.service.ContinueReadingRecentService;
import me.bombom.api.v1.reading.service.ReadingRankingService;
import me.bombom.api.v1.reading.service.ReadingService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/members/me/reading")
public class ReadingController implements ReadingControllerApi{

    private final ReadingService readingService;
    private final ContinueReadingRecentService continueReadingRecentService;
    private final ReadingRankingService readingRankingService;

    @Override
    @PatchMapping("/progress/week/goal")
    public WeeklyGoalCountResponse updateWeeklyGoalCount(
            @LoginMember Member member,
            @NotNull(message = "주간 목표 개수는 필수 입력 값입니다.") @Positive(message = "주간 목표 개수는 양수여야 합니다.") Integer weeklyGoalCount){
        return readingService.updateWeeklyGoalCount(member.getId(), weeklyGoalCount);
    }

    @Override
    @GetMapping
    public ReadingInformationResponse getReadingInformation(@LoginMember Member member){
        return readingService.getReadingInformation(member);
    }

    @Override
    @GetMapping("/month/rank")
    public MonthlyReadingRankingResponse getMonthlyReadingRank(@RequestParam @Positive(message = "limit는 1 이상의 값이어야 합니다.") int limit) {
        return readingService.getMonthlyReadingRank(limit);
    }

    @Override
    @GetMapping("/streak/rank")
    public ContinueReadingRankingResponse getContinueReadingRank(
            @RequestParam @Positive(message = "limit는 1 이상의 값이어야 합니다.") int limit
    ) {
        return readingService.getContinueReadingRank(limit);
    }

    @Override
    @GetMapping("/rookie/rank")
    public RookieReadingRankingResponse getRookieReadingRank(
            @RequestParam
            @Positive(message = "limit는 1 이상의 값이어야 합니다.")
            @Max(value = MAX_RANKING_LIMIT, message = RANKING_LIMIT_MESSAGE)
            int limit
    ) {
        return readingRankingService.getRookieReadingRank(limit);
    }

    @Override
    @GetMapping("/year/rank")
    public YearlyReadingRankingResponse getYearlyReadingRank(
            @RequestParam
            @Positive(message = "limit는 1 이상의 값이어야 합니다.")
            @Max(value = MAX_RANKING_LIMIT, message = RANKING_LIMIT_MESSAGE)
            int limit
    ) {
        return readingRankingService.getYearlyReadingRank(limit);
    }

    @Override
    @GetMapping("/month/rank/me")
    public MemberMonthlyReadingRankResponse getMemberMonthlyRank(@LoginMember Member member) {
        return readingService.getMemberMonthlyReadingRank(member);
    }

    @Override
    @GetMapping("/streak/rank/me")
    public MemberContinueReadingRankResponse getMemberContinueReadingRank(@LoginMember Member member) {
        return readingService.getMemberContinueReadingRank(member);
    }

    @Override
    @GetMapping("/streak/recent")
    public RecentContinueReadingResponse getRecentContinueReading(
            @LoginMember Member member,
            @RequestParam(defaultValue = DEFAULT_STREAK_DAYS)
            @Min(value = StreakPeriod.MIN_DAYS, message = STREAK_DAYS_RANGE_MESSAGE)
            @Max(value = StreakPeriod.MAX_DAYS, message = STREAK_DAYS_RANGE_MESSAGE)
            int days
    ) {
        return continueReadingRecentService.getRecentContinueReading(member, days);
    }

    @Override
    @GetMapping("/month")
    public MemberMonthlyReadingCountResponse getMemberMonthlyReadingCount(@LoginMember Member member) {
        return readingService.getMemberMonthlyReadingCount(member);
    }
}
