package vn.restauranthub.common.ratelimit;

import java.time.Duration;

public interface RateLimiter {

    /**
     * Checks whether the given key is currently allowed without recording a failure.
     */
    boolean isAllowed(String key, int maxAttempts, Duration window);

    /**
     * Records a failed attempt for the given key within the sliding window.
     */
    void recordFailure(String key, Duration window);

    /**
     * Resets recorded attempts for the given key (e.g., after successful authentication).
     */
    void reset(String key);
}
