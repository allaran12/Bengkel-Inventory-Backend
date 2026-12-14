package com.bengkel.inventory.module.auth.controller;

import com.bengkel.inventory.exception.BusinessException;
import com.bengkel.inventory.exception.ErrorCode;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.function.LongSupplier;
import org.springframework.stereotype.Component;

@Component
public class LoginRateLimiter {
    private static final int LIMIT = 10;
    private static final int MAX_ADDRESSES = 1024;
    private static final long WINDOW_NANOS = Duration.ofMinutes(1).toNanos();

    private final LongSupplier clock;
    private final Map<String, Window> attempts = new HashMap<>();

    public LoginRateLimiter() {
        this(System::nanoTime);
    }

    LoginRateLimiter(LongSupplier clock) {
        this.clock = clock;
    }

    synchronized void check(String address) {
        long now = clock.getAsLong();
        attempts.values().removeIf(window -> now - window.started() >= WINDOW_NANOS);
        Window window = attempts.get(address);
        if (window == null && attempts.size() >= MAX_ADDRESSES
                || window != null && window.count() >= LIMIT) {
            throw new BusinessException(ErrorCode.TOO_MANY_REQUESTS);
        }
        attempts.put(address, window == null ? new Window(now, 1) : new Window(window.started(), window.count() + 1));
    }

    private record Window(long started, int count) {
    }
}
