package me.bombom.api.v1.literacyquiz.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import me.bombom.api.v1.literacyquiz.config.LiteracyQuizProperties;
import org.junit.jupiter.api.Test;

class LiteracyQuizStartRateLimiterTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-11-28T03:00:00Z"), ZoneId.of("Asia/Seoul"));

    @Test
    void IPv6는_앞_64비트로_묶고_표기가_달라도_같은_키다() {
        assertThat(LiteracyQuizStartRateLimiter.toLimitKey("2001:db8:abcd:12::1"))
                .isEqualTo("2001:db8:abcd:12::/64");
        assertThat(LiteracyQuizStartRateLimiter.toLimitKey("2001:0DB8:ABCD:0012:ffff:1:2:3"))
                .isEqualTo("2001:db8:abcd:12::/64");
        assertThat(LiteracyQuizStartRateLimiter.toLimitKey("::1"))
                .isEqualTo("0:0:0:0::/64");
        assertThat(LiteracyQuizStartRateLimiter.toLimitKey("::ffff:203.0.113.9"))
                .isEqualTo("0:0:0:0::/64");
        assertThat(LiteracyQuizStartRateLimiter.toLimitKey("2001:db8:abcd:13::1"))
                .isNotEqualTo(LiteracyQuizStartRateLimiter.toLimitKey("2001:db8:abcd:12::1"));
    }

    @Test
    void IPv4와_해석할_수_없는_IPv6는_문자열_그대로_키로_쓴다() {
        assertThat(LiteracyQuizStartRateLimiter.toLimitKey("203.0.113.9")).isEqualTo("203.0.113.9");
        assertThat(LiteracyQuizStartRateLimiter.toLimitKey("1::2::3")).isEqualTo("1::2::3");
        assertThat(LiteracyQuizStartRateLimiter.toLimitKey("12345::1")).isEqualTo("12345::1");
    }

    @Test
    void 같은_키는_한도까지만_허용한다() {
        LiteracyQuizStartRateLimiter limiter = limiter(2, 100);

        assertThat(limiter.tryAcquire("203.0.113.9")).isTrue();
        assertThat(limiter.tryAcquire("203.0.113.9")).isTrue();
        assertThat(limiter.tryAcquire("203.0.113.9")).isFalse();
        assertThat(limiter.tryAcquire("203.0.113.10")).isTrue();
    }

    @Test
    void 세는_IP_수가_상한에_닿으면_새_IP는_세지_않고_통과시킨다() {
        LiteracyQuizStartRateLimiter limiter = limiter(1, 2);
        limiter.tryAcquire("203.0.113.1");
        limiter.tryAcquire("203.0.113.2");

        assertThat(limiter.tryAcquire("203.0.113.3")).isTrue();
        assertThat(limiter.tryAcquire("203.0.113.3")).isTrue();
        assertThat(limiter.tryAcquire("203.0.113.1")).isFalse();
    }

    private LiteracyQuizStartRateLimiter limiter(int startLimitPerHour, int maxTrackedIps) {
        LiteracyQuizProperties properties = new LiteracyQuizProperties(
                "https://www.bombom.news",
                startLimitPerHour,
                maxTrackedIps,
                30
        );
        return new LiteracyQuizStartRateLimiter(properties, FIXED_CLOCK);
    }
}
