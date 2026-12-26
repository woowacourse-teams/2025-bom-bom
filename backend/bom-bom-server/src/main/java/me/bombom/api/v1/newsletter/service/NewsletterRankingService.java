package me.bombom.api.v1.newsletter.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.common.Language;
import me.bombom.api.v1.common.PreviousRanks;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorContextKeys;
import me.bombom.api.v1.common.exception.ErrorDetail;
import me.bombom.api.v1.common.exception.UnauthorizedException;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.repository.MemberRepository;
import me.bombom.api.v1.newsletter.domain.NewsletterPublicationStatus;
import me.bombom.api.v1.newsletter.domain.NewsletterRankingAgeGroup;
import me.bombom.api.v1.newsletter.domain.NewsletterRankingSort;
import me.bombom.api.v1.newsletter.dto.NewsletterRankResponse;
import me.bombom.api.v1.newsletter.dto.NewsletterRankingResponse;
import me.bombom.api.v1.newsletter.repository.NewsletterRankingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NewsletterRankingService {

    private final NewsletterRankingRepository newsletterRankingRepository;
    private final MemberRepository memberRepository;

    public NewsletterRankingResponse getRanking(
            Long memberId,
            NewsletterRankingSort sort,
            NewsletterRankingAgeGroup ageGroup,
            Language language,
            int limit
    ) {
        if (!ageGroup.isAll()) {
            validateBirthDateRegistered(memberId);
        }
        return newsletterRankingRepository.findLastRankedDate()
                .map(rankedDate -> getRanking(rankedDate, memberId, sort, ageGroup, language, limit))
                .orElseGet(NewsletterRankingResponse::empty);
    }

    private NewsletterRankingResponse getRanking(
            LocalDate rankedDate,
            Long memberId,
            NewsletterRankingSort sort,
            NewsletterRankingAgeGroup ageGroup,
            Language language,
            int limit
    ) {
        Optional<LocalDate> previousRankedDate = newsletterRankingRepository.findLastRankedDateBefore(rankedDate);
        PreviousRanks previousRanks = new PreviousRanks(
                previousRankedDate.orElse(null),
                previousRankedDate.isPresent()
        );
        List<NewsletterRankResponse> data = newsletterRankingRepository.findRanking(
                        rankedDate,
                        previousRanks.rankedDate(),
                        sort,
                        ageGroup,
                        NewsletterPublicationStatus.ACTIVE,
                        memberId,
                        language.code(),
                        limit
                )
                .stream()
                .map(flat -> NewsletterRankResponse.of(flat, previousRanks))
                .toList();
        return new NewsletterRankingResponse(rankedDate, data);
    }

    /**
     * 연령별 순위는 생년월일을 등록한 회원만 본다. 세션의 회원 정보는 방금 등록한 생년월일을 모를 수 있어 DB에서 읽는다.
     */
    private void validateBirthDateRegistered(Long memberId) {
        if (memberId == null) {
            throw new UnauthorizedException(ErrorDetail.UNAUTHORIZED);
        }
        boolean registered = memberRepository.findById(memberId)
                .map(Member::getBirthDate)
                .isPresent();
        if (!registered) {
            throw new CIllegalArgumentException(ErrorDetail.FORBIDDEN_RESOURCE)
                    .addContext(ErrorContextKeys.MEMBER_ID, memberId)
                    .addContext(ErrorContextKeys.OPERATION, "getNewsletterRanking");
        }
    }
}
