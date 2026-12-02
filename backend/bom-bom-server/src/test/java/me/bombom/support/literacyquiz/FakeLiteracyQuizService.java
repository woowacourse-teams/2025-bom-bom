package me.bombom.support.literacyquiz;

import java.time.Clock;
import me.bombom.api.v1.literacyquiz.config.LiteracyQuizProperties;
import me.bombom.api.v1.literacyquiz.repository.LiteracyQuizAttemptRepository;
import me.bombom.api.v1.literacyquiz.service.LiteracyQuizService;
import me.bombom.api.v1.literacyquiz.service.LiteracyQuizStatisticsCache;
import me.bombom.support.testdouble.ResettableTestDouble;

/**
 * 기본은 실제 서비스와 똑같이 동작하고, 기록 연결이 실패하는 상황이 필요한 테스트에서만 연결 중 예외를 던진다.
 */
public class FakeLiteracyQuizService extends LiteracyQuizService implements ResettableTestDouble {

    private boolean linkVisitorFails;

    public FakeLiteracyQuizService(
            LiteracyQuizAttemptRepository literacyQuizAttemptRepository,
            LiteracyQuizStatisticsCache literacyQuizStatisticsCache,
            LiteracyQuizProperties properties,
            Clock clock
    ) {
        super(literacyQuizAttemptRepository, literacyQuizStatisticsCache, properties, clock);
    }

    public void failLinkVisitor() {
        linkVisitorFails = true;
    }

    @Override
    public void reset() {
        linkVisitorFails = false;
    }

    @Override
    public int linkVisitor(Long memberId, String visitorId) {
        if (linkVisitorFails) {
            throw new IllegalStateException("테스트용 문해력 평가 기록 연결 실패");
        }
        return super.linkVisitor(memberId, visitorId);
    }
}
