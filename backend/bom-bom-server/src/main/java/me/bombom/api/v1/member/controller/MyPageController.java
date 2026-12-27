package me.bombom.api.v1.member.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.common.Language;
import me.bombom.api.v1.common.resolver.LoginMember;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.dto.response.CategoryStatsResponse;
import me.bombom.api.v1.member.dto.response.RankSummaryResponse;
import me.bombom.api.v1.member.service.MemberService;
import me.bombom.api.v1.member.service.MyPageService;
import me.bombom.openapi.monthlyreport.model.MonthlyReportRequest;
import me.bombom.openapi.mypage.api.MyPageApi;
import me.bombom.openapi.mypage.model.MemberJoinDaysResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/members/me")
public class MyPageController implements MyPageApi, MyPageControllerApi {

    private final MemberService memberService;
    private final MyPageService myPageService;

    @Override
    @GetMapping("/join-days")
    public MemberJoinDaysResponse getMemberJoinDays(@LoginMember Member member) {
        return memberService.getJoinDays(member);
    }

    @Override
    @GetMapping("/rank")
    public RankSummaryResponse getRankSummary(
            @LoginMember Member member,
            @RequestParam(required = false) String type
    ) {
        if (type == null) {
            return myPageService.getRankSummary(member);
        }
        return myPageService.getRankSummary(member, type);
    }

    @Override
    @GetMapping("/category-stats")
    public CategoryStatsResponse getCategoryStats(
            @LoginMember Member member,
            @Valid @ModelAttribute MonthlyReportRequest request,
            @RequestParam(defaultValue = "ko") String language
    ) {
        return myPageService.getCategoryStats(member, request, Language.fromQuery(language));
    }
}
