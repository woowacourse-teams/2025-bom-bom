package me.bombom.api.v1.bomi.event;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.List;
import me.bombom.api.v1.bomi.domain.BomiUnlockType;
import me.bombom.api.v1.bomi.service.BomiUnlockService;
import me.bombom.api.v1.challenge.event.ChallengeCompletedEvent;
import me.bombom.api.v1.challenge.event.ChallengeJoinedEvent;
import me.bombom.api.v1.reading.event.ContinueReadingIncreasedEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

/**
 * 재시도는 스프링 프록시가 처리하므로 리스너와 재시도 설정만 올린다. @Async는 켜지 않아 호출이 동기로 끝난다.
 */
@SpringJUnitConfig(BomiUnlockEventListenerTest.Config.class)
class BomiUnlockEventListenerTest {

    @Autowired
    private BomiUnlockEventListener bomiUnlockEventListener;

    @Autowired
    private BomiUnlockService bomiUnlockService;

    @AfterEach
    void tearDown() {
        reset(bomiUnlockService);
    }

    @Test
    void 연속_읽기_일수가_늘면_그_회원의_연속_읽기_조건을_판단한다() {
        bomiUnlockEventListener.on(new ContinueReadingIncreasedEvent(1L, 7));

        verify(bomiUnlockService).unlock(BomiUnlockType.STREAK_DAYS, List.of(1L));
    }

    @Test
    void 챌린지가_끝나면_참여자의_챌린지_수료_조건을_판단한다() {
        bomiUnlockEventListener.on(new ChallengeCompletedEvent(10L, List.of(1L, 2L)));

        verify(bomiUnlockService).unlock(BomiUnlockType.CHALLENGE_COMPLETE, List.of(1L, 2L));
    }

    @Test
    void 챌린지에_참여하면_참여자의_챌린지_참여_조건을_판단한다() {
        bomiUnlockEventListener.on(new ChallengeJoinedEvent(10L, List.of(1L, 2L)));

        verify(bomiUnlockService).unlock(BomiUnlockType.CHALLENGE_JOIN, List.of(1L, 2L));
    }

    @Test
    void 일시적_DB_오류면_최초_호출을_포함해_세_번까지_시도하고_예외를_밖으로_던지지_않는다() {
        willThrow(new CannotAcquireLockException("락 대기 초과")).given(bomiUnlockService).unlock(any(), anyCollection());

        assertThatCode(() -> bomiUnlockEventListener.on(new ContinueReadingIncreasedEvent(1L, 7)))
                .doesNotThrowAnyException();
        verify(bomiUnlockService, times(3)).unlock(any(), anyCollection());
    }

    @Test
    void 일시적이지_않은_오류는_재시도하지_않고_예외를_밖으로_던지지_않는다() {
        willThrow(new IllegalStateException("코드 오류")).given(bomiUnlockService).unlock(any(), anyCollection());

        assertThatCode(() -> bomiUnlockEventListener.on(new ContinueReadingIncreasedEvent(1L, 7)))
                .doesNotThrowAnyException();
        verify(bomiUnlockService, times(1)).unlock(any(), anyCollection());
    }

    @Configuration
    @EnableRetry
    static class Config {

        @Bean
        BomiUnlockService bomiUnlockService() {
            return mock(BomiUnlockService.class);
        }

        @Bean
        BomiUnlockEventListener bomiUnlockEventListener(BomiUnlockService bomiUnlockService) {
            return new BomiUnlockEventListener(bomiUnlockService);
        }
    }
}
