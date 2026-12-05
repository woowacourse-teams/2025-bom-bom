package me.bombom.api.v1.literacyquiz.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.literacyquiz.config.LiteracyQuizProperties;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorDetail;
import me.bombom.api.v1.literacyquiz.domain.LiteracyQuizAnswers;
import me.bombom.api.v1.literacyquiz.domain.LiteracyQuizAttempt;
import me.bombom.api.v1.literacyquiz.domain.LiteracyQuizAttemptCode;
import me.bombom.api.v1.literacyquiz.domain.LiteracyQuizNickname;
import me.bombom.api.v1.literacyquiz.domain.LiteracyQuizQuestion;
import me.bombom.api.v1.literacyquiz.dto.request.ClaimLiteracyQuizAttemptsRequest;
import me.bombom.api.v1.literacyquiz.dto.request.RegisterLiteracyQuizNicknameRequest;
import me.bombom.api.v1.literacyquiz.dto.request.StartLiteracyQuizAttemptRequest;
import me.bombom.api.v1.literacyquiz.dto.request.SubmitLiteracyQuizAttemptRequest;
import me.bombom.api.v1.literacyquiz.dto.response.LiteracyQuizMyRankResponse;
import me.bombom.api.v1.literacyquiz.dto.response.LiteracyQuizNicknameResponse;
import me.bombom.api.v1.literacyquiz.dto.response.LiteracyQuizQuestionResultResponse;
import me.bombom.api.v1.literacyquiz.dto.response.LiteracyQuizRankerResponse;
import me.bombom.api.v1.literacyquiz.dto.response.LiteracyQuizRankingResponse;
import me.bombom.api.v1.literacyquiz.dto.response.LiteracyQuizRecordResponse;
import me.bombom.api.v1.literacyquiz.dto.response.LiteracyQuizSubmissionResponse;
import me.bombom.api.v1.literacyquiz.dto.response.LiteracyQuizSummaryResponse;
import me.bombom.api.v1.literacyquiz.dto.response.StartLiteracyQuizAttemptResponse;
import me.bombom.api.v1.literacyquiz.repository.LiteracyQuizAttemptRepository;
import me.bombom.api.v1.member.domain.Member;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LiteracyQuizService {

    private static final int TOP_SIZE = 20;
    private static final int AROUND_SIZE = 2;
    private static final int CODE_GENERATION_ATTEMPTS = 5;

    private final LiteracyQuizAttemptRepository literacyQuizAttemptRepository;
    private final LiteracyQuizStatisticsCache literacyQuizStatisticsCache;
    private final LiteracyQuizProperties properties;
    private final Clock clock;

    /**
     * 15초 캐시를 먼저 보고, 없을 때만 DB를 읽는다. 캐시를 볼 때 커넥션을 빌리지 않도록 트랜잭션을 열지 않는다.
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public LiteracyQuizSummaryResponse getSummary() {
        return literacyQuizStatisticsCache.getSummary(() -> {
            LiteracyQuizRecordResponse topRanker = literacyQuizAttemptRepository
                    .findRegisteredInRankOrder(PageRequest.of(0, 1))
                    .stream()
                    .findFirst()
                    .map(LiteracyQuizRecordResponse::from)
                    .orElse(null);
            return new LiteracyQuizSummaryResponse(
                    countParticipants(),
                    literacyQuizAttemptRepository.countByRankedTrueAndHiddenFalse(),
                    topRanker
            );
        });
    }

    /**
     * 그 방문자의 첫 시도만 순위 대상이다. 로그인했으면 회원 기준으로도 첫 시도인지 본다.
     * IP당 시작 횟수 제한은 컨트롤러가 트랜잭션 밖에서 먼저 검사한다.
     */
    @Transactional
    public StartLiteracyQuizAttemptResponse start(Member member, StartLiteracyQuizAttemptRequest request) {
        String visitorId = request.visitorId().strip();
        Long memberId = member == null ? null : member.getId();
        boolean ranked = !literacyQuizAttemptRepository.existsByVisitorId(visitorId)
                && (memberId == null || !literacyQuizAttemptRepository.existsByMemberId(memberId));

        LiteracyQuizAttempt attempt = LiteracyQuizAttempt.builder()
                .attemptCode(generateUniqueCode())
                .visitorId(visitorId)
                .memberId(memberId)
                .invitedByCode(findExistingCode(request.invitedByCode()))
                .entrySource(StringUtils.hasText(request.entrySource()) ? request.entrySource().strip() : null)
                .platform(request.platform())
                .ranked(ranked)
                .startedAt(LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS))
                .build();
        return StartLiteracyQuizAttemptResponse.from(literacyQuizAttemptRepository.save(attempt));
    }

    /**
     * 이미 제출한 시도에 같은 방문자가 다시 보내면(응답을 받기 전에 연결이 끊겨 재시도한 경우) 새 답안은 무시하고
     * 저장된 결과를 다시 돌려준다. 예상 순위와 참여자 수는 지금 기준으로 다시 계산한다.
     */
    @Transactional
    public LiteracyQuizSubmissionResponse submit(String attemptCode, SubmitLiteracyQuizAttemptRequest request) {
        LiteracyQuizAttempt attempt = findOwnedAttemptForUpdate(attemptCode, request.visitorId());
        if (attempt.isSubmitted()) {
            return toSubmissionResponse(attempt, LiteracyQuizAnswers.fromStoredValue(attempt.getAnswers()));
        }
        LiteracyQuizAnswers answers = new LiteracyQuizAnswers(request.answers());
        attempt.submit(answers, LocalDateTime.now(clock), properties.minRankedSeconds());
        literacyQuizAttemptRepository.flush();
        return toSubmissionResponse(attempt, answers);
    }

    private LiteracyQuizSubmissionResponse toSubmissionResponse(LiteracyQuizAttempt attempt, LiteracyQuizAnswers answers) {
        Integer expectedRank = attempt.isRanked() ? rankOf(attempt) : null;
        return new LiteracyQuizSubmissionResponse(
                attempt.getCorrectCount(),
                attempt.getElapsedSeconds(),
                attempt.isRanked(),
                expectedRank,
                countParticipants(),
                toQuestionResults(answers)
        );
    }

    @Transactional
    public LiteracyQuizNicknameResponse registerNickname(String attemptCode, RegisterLiteracyQuizNicknameRequest request) {
        LiteracyQuizAttempt attempt = findOwnedAttemptForUpdate(attemptCode, request.visitorId());
        attempt.registerNickname(LiteracyQuizNickname.normalize(request.nickname()), LocalDateTime.now(clock));
        return new LiteracyQuizNicknameResponse(rankOf(attempt));
    }

    public LiteracyQuizRankingResponse getRanking(String attemptCode) {
        LiteracyQuizAttempt myAttempt = findRankedSubmission(attemptCode).orElse(null);
        List<LiteracyQuizAttempt> registered = literacyQuizAttemptRepository.findRegisteredInRankOrder(
                PageRequest.of(0, TOP_SIZE)
        );
        if (myAttempt == null) {
            return new LiteracyQuizRankingResponse(countParticipants(), toTop(registered, null, 0), null, List.of());
        }

        int myRank = rankOf(myAttempt);
        LiteracyQuizMyRankResponse me = new LiteracyQuizMyRankResponse(
                myRank,
                myAttempt.getNickname(),
                myAttempt.getCorrectCount(),
                myAttempt.getElapsedSeconds()
        );
        List<LiteracyQuizRankerResponse> around = myRank > TOP_SIZE ? toAround(myAttempt, myRank) : List.of();
        return new LiteracyQuizRankingResponse(countParticipants(), toTop(registered, myAttempt, myRank), me, around);
    }

    public LiteracyQuizRecordResponse getChallenge(String attemptCode) {
        return findSubmission(attemptCode)
                .map(LiteracyQuizRecordResponse::from)
                .orElseThrow(() -> notFound(attemptCode));
    }

    public Optional<LiteracyQuizAttempt> findSubmission(String attemptCode) {
        if (!LiteracyQuizAttemptCode.hasValidLength(attemptCode)) {
            return Optional.empty();
        }
        return literacyQuizAttemptRepository.findByAttemptCode(attemptCode)
                .filter(LiteracyQuizAttempt::isSubmitted);
    }

    /**
     * 로그인 전에 푼 시도에 회원을 이어 붙인다. 이미 다른 회원이 붙은 시도는 건드리지 않는다.
     */
    @Transactional
    public void claim(Member member, ClaimLiteracyQuizAttemptsRequest request) {
        linkVisitor(member.getId(), request.visitorId());
    }

    /**
     * 그 방문자가 비회원으로 푼 시도에 회원을 붙이고, 붙인 시도 수를 돌려준다.
     * 방문자 식별값이 비어 있으면 아무것도 하지 않는다. 이미 회원이 붙은 시도는 건드리지 않는다.
     */
    @Transactional
    public int linkVisitor(Long memberId, String visitorId) {
        if (!StringUtils.hasText(visitorId)) {
            return 0;
        }
        return literacyQuizAttemptRepository.assignMemberByVisitorId(visitorId.strip(), memberId);
    }

    /**
     * 탈퇴하면 시도와 회원의 연결만 끊는다. 점수와 닉네임은 랭킹 집계를 위해 남긴다.
     */
    @Transactional
    public void clearMemberIdByMemberId(Long memberId) {
        literacyQuizAttemptRepository.clearMemberId(memberId);
    }

    private long countParticipants() {
        return literacyQuizStatisticsCache.getParticipantCount(
                literacyQuizAttemptRepository::countByRankedTrueAndHiddenFalseAndSubmittedAtIsNotNull
        );
    }

    /**
     * 시도를 만든 방문자만 제출·닉네임 등록을 할 수 있다. 남의 코드면 코드가 있는지조차 알리지 않도록 404로 답한다.
     */
    private LiteracyQuizAttempt findOwnedAttemptForUpdate(String attemptCode, String visitorId) {
        return literacyQuizAttemptRepository.findByAttemptCodeForUpdate(attemptCode)
                .filter(attempt -> attempt.isOwnedBy(visitorId.strip()))
                .orElseThrow(() -> notFound(attemptCode));
    }

    private Optional<LiteracyQuizAttempt> findRankedSubmission(String attemptCode) {
        return findSubmission(attemptCode).filter(LiteracyQuizAttempt::isRanked);
    }

    /**
     * 닉네임을 등록한 시도 중 나보다 앞선 수 + 1. 아직 등록하지 않았으면 등록했을 때의 순위다.
     */
    private int rankOf(LiteracyQuizAttempt attempt) {
        long aheadCount = literacyQuizAttemptRepository.countRegisteredAhead(
                attempt.getId(),
                attempt.getCorrectCount(),
                attempt.getElapsedSeconds(),
                attempt.getSubmittedAt()
        );
        return (int) aheadCount + 1;
    }

    /**
     * 내 기록이 목록에 없는데(닉네임 미등록 또는 숨김) 20위 안이면 그 자리에 끼워 넣고, 뒤 순위를 한 칸씩 민다.
     */
    private List<LiteracyQuizRankerResponse> toTop(
            List<LiteracyQuizAttempt> registered,
            LiteracyQuizAttempt myAttempt,
            int myRank
    ) {
        List<LiteracyQuizAttempt> ordered = new ArrayList<>(registered);
        if (myAttempt != null && !myAttempt.isListed() && myRank <= TOP_SIZE) {
            ordered.add(myRank - 1, myAttempt);
        }
        List<LiteracyQuizAttempt> top = ordered.subList(0, Math.min(TOP_SIZE, ordered.size()));
        return IntStream.range(0, top.size())
                .mapToObj(index -> toRanker(top.get(index), index + 1, myAttempt))
                .toList();
    }

    private List<LiteracyQuizRankerResponse> toAround(LiteracyQuizAttempt myAttempt, int myRank) {
        PageRequest page = PageRequest.of(0, AROUND_SIZE);
        List<LiteracyQuizAttempt> ahead = new ArrayList<>(literacyQuizAttemptRepository.findRegisteredAhead(
                myAttempt.getId(),
                myAttempt.getCorrectCount(),
                myAttempt.getElapsedSeconds(),
                myAttempt.getSubmittedAt(),
                page
        )).reversed();
        List<LiteracyQuizAttempt> behind = literacyQuizAttemptRepository.findRegisteredBehind(
                myAttempt.getId(),
                myAttempt.getCorrectCount(),
                myAttempt.getElapsedSeconds(),
                myAttempt.getSubmittedAt(),
                page
        );

        List<LiteracyQuizRankerResponse> around = new ArrayList<>();
        for (int index = 0; index < ahead.size(); index++) {
            around.add(toRanker(ahead.get(index), myRank - ahead.size() + index, myAttempt));
        }
        around.add(toRanker(myAttempt, myRank, myAttempt));
        for (int index = 0; index < behind.size(); index++) {
            around.add(toRanker(behind.get(index), myRank + 1 + index, myAttempt));
        }
        return around;
    }

    private LiteracyQuizRankerResponse toRanker(
            LiteracyQuizAttempt attempt,
            int rank,
            LiteracyQuizAttempt myAttempt
    ) {
        return new LiteracyQuizRankerResponse(
                rank,
                attempt.getNickname(),
                attempt.getCorrectCount(),
                attempt.getElapsedSeconds(),
                myAttempt != null && attempt.getId().equals(myAttempt.getId())
        );
    }

    private List<LiteracyQuizQuestionResultResponse> toQuestionResults(LiteracyQuizAnswers answers) {
        List<LiteracyQuizQuestion> questions = LiteracyQuizQuestion.inOrder();
        return IntStream.range(0, questions.size())
                .mapToObj(index -> new LiteracyQuizQuestionResultResponse(
                        questions.get(index).getNumber(),
                        answers.isCorrect(index),
                        questions.get(index).getAnswer(),
                        questions.get(index).getExplanation()
                ))
                .toList();
    }

    private String generateUniqueCode() {
        for (int trial = 0; trial < CODE_GENERATION_ATTEMPTS; trial++) {
            String code = LiteracyQuizAttemptCode.generate();
            if (!literacyQuizAttemptRepository.existsByAttemptCode(code)) {
                return code;
            }
        }
        throw new IllegalStateException("문해력 평가 시도 코드를 만들지 못했습니다.");
    }

    private String findExistingCode(String invitedByCode) {
        if (!StringUtils.hasText(invitedByCode)) {
            return null;
        }
        String code = invitedByCode.strip();
        if (!LiteracyQuizAttemptCode.hasValidLength(code) || !literacyQuizAttemptRepository.existsByAttemptCode(code)) {
            return null;
        }
        return code;
    }

    private CIllegalArgumentException notFound(String attemptCode) {
        return new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                .addContext("attemptCode", attemptCode);
    }
}
