package vn.restauranthub.common.ratelimit;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class InMemoryRateLimiterTest {

    private static final Duration FIVE_MINUTES = Duration.ofMinutes(5);

    @Test
    void blocksAfterFiveFailuresWithinFiveMinutesAndRecoversAfterWindowExpires() {
        AtomicReference<Instant> current = new AtomicReference<>(Instant.parse("2026-12-08T10:00:00Z"));
        Clock mutableClock = new Clock() {
            @Override
            public ZoneId getZone() {
                return ZoneOffset.UTC;
            }

            @Override
            public Clock withZone(ZoneId zone) {
                return this;
            }

            @Override
            public Instant instant() {
                return current.get();
            }
        };

        InMemoryRateLimiter limiter = new InMemoryRateLimiter(mutableClock);
        String key = "login:alice:127.0.0.1";

        for (int i = 0; i < 5; i++) {
            assertThat(limiter.isAllowed(key, 5, FIVE_MINUTES)).isTrue();
            limiter.recordFailure(key, FIVE_MINUTES);
        }

        assertThat(limiter.isAllowed(key, 5, FIVE_MINUTES)).isFalse();

        current.set(current.get().plus(Duration.ofMinutes(5)).plusSeconds(1));
        assertThat(limiter.isAllowed(key, 5, FIVE_MINUTES)).isTrue();
    }

    @Test
    void resetClearsPreviousFailures() {
        InMemoryRateLimiter limiter = new InMemoryRateLimiter(Clock.fixed(
                Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC));
        String key = "login:bob:127.0.0.1";

        for (int i = 0; i < 5; i++) {
            limiter.recordFailure(key, FIVE_MINUTES);
        }
        assertThat(limiter.isAllowed(key, 5, FIVE_MINUTES)).isFalse();

        limiter.reset(key);
        assertThat(limiter.isAllowed(key, 5, FIVE_MINUTES)).isTrue();
    }
}
