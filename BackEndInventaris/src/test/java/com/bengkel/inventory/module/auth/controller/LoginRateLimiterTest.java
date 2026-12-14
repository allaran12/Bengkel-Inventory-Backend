package com.bengkel.inventory.module.auth.controller;

import com.bengkel.inventory.exception.BusinessException;
import com.bengkel.inventory.exception.ErrorCode;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoginRateLimiterTest {
    @Test
    void limitsOneAddressAndLetsItTryAgainAfterTheWindow() {
        var clock = new AtomicLong();
        var limiter = new LoginRateLimiter(clock::get);
        for (int attempt = 0; attempt < 10; attempt++) limiter.check("127.0.0.1");

        assertThatThrownBy(() -> limiter.check("127.0.0.1"))
                .isInstanceOfSatisfying(BusinessException.class,
                        error -> org.assertj.core.api.Assertions.assertThat(error.getErrorCode())
                                .isEqualTo(ErrorCode.TOO_MANY_REQUESTS));
        limiter.check("127.0.0.2");
        clock.addAndGet(Duration.ofMinutes(1).toNanos());
        limiter.check("127.0.0.1");
    }
}
