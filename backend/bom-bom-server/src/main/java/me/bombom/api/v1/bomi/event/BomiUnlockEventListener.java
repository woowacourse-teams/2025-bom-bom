package me.bombom.api.v1.bomi.event;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.bombom.api.v1.bomi.domain.BomiUnlockType;
import me.bombom.api.v1.bomi.service.BomiUnlockService;
import me.bombom.api.v1.challenge.event.ChallengeCompletedEvent;
import me.bombom.api.v1.challenge.event.ChallengeJoinedEvent;
import me.bombom.api.v1.reading.event.ContinueReadingIncreasedEvent;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class BomiUnlockEventListener {

    private final BomiUnlockService bomiUnlockService;

    @Async("bomiUnlockExecutor")
    @TransactionalEventListener
    @Retryable(
            retryFor = TransientDataAccessException.class,
            maxAttempts = 3, // 최초 호출 포함
            backoff = @Backoff(delay = 500, multiplier = 2, random = true)
    )
    public void on(ContinueReadingIncreasedEvent event) {
        bomiUnlockService.unlock(BomiUnlockType.STREAK_DAYS, List.of(event.memberId()));
    }

    @Async("bomiUnlockExecutor")
    @TransactionalEventListener
    @Retryable(
            retryFor = TransientDataAccessException.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 500, multiplier = 2, random = true)
    )
    public void on(ChallengeCompletedEvent event) {
        bomiUnlockService.unlock(BomiUnlockType.CHALLENGE_COMPLETE, event.memberIds());
    }

    @Async("bomiUnlockExecutor")
    @TransactionalEventListener
    @Retryable(
            retryFor = TransientDataAccessException.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 500, multiplier = 2, random = true)
    )
    public void on(ChallengeJoinedEvent event) {
        bomiUnlockService.unlock(BomiUnlockType.CHALLENGE_JOIN, event.memberIds());
    }

    @Recover
    void recover(Exception e, ChallengeJoinedEvent event) {
        log.error("봄이 아이템 해금 실패 - type={}, challengeId={}, memberCount={}",
                BomiUnlockType.CHALLENGE_JOIN, event.challengeId(), event.memberIds().size(), e);
    }

    @Recover
    void recover(Exception e, ChallengeCompletedEvent event) {
        log.error("봄이 아이템 해금 실패 - type={}, challengeId={}, memberCount={}",
                BomiUnlockType.CHALLENGE_COMPLETE, event.challengeId(), event.memberIds().size(), e);
    }

    @Recover
    void recover(Exception e, ContinueReadingIncreasedEvent event) {
        log.error("봄이 아이템 해금 실패 - type={}, memberId={}", BomiUnlockType.STREAK_DAYS, event.memberId(), e);
    }
}
