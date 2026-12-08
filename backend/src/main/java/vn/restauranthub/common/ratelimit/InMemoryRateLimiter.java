package vn.restauranthub.common.ratelimit;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class InMemoryRateLimiter implements RateLimiter {

    private final Clock clock;
    private final ConcurrentHashMap<String, Deque<Instant>> attempts = new ConcurrentHashMap<>();

    public InMemoryRateLimiter(Clock clock) {
        this.clock = clock;
    }

    @Override
    public boolean isAllowed(String key, int maxAttempts, Duration window) {
        Deque<Instant> queue = attempts.get(key);
        if (queue == null) {
            return true;
        }
        Instant cutoff = clock.instant().minus(window);
        synchronized (queue) {
            evictExpired(queue, cutoff);
            return queue.size() < maxAttempts;
        }
    }

    @Override
    public void recordFailure(String key, Duration window) {
        Instant now = clock.instant();
        Instant cutoff = now.minus(window);
        Deque<Instant> queue = attempts.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (queue) {
            evictExpired(queue, cutoff);
            queue.addLast(now);
        }
    }

    @Override
    public void reset(String key) {
        attempts.remove(key);
    }

    private void evictExpired(Deque<Instant> queue, Instant cutoff) {
        while (!queue.isEmpty() && !queue.peekFirst().isAfter(cutoff)) {
            queue.pollFirst();
        }
    }
}
