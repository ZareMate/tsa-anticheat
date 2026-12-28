package com.zaremate.tsa_anticheat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClickReportLimiterTest {
    @Test
    void validatesBeforeSpendingCredit() {
        var limiter = new ClickReportLimiter();
        assertFalse(limiter.accept(-1, 0, 1000, 0));
        assertFalse(limiter.accept(0, 10001, 1000, 0));
        assertFalse(limiter.accept(0, 0, 999, 0));
        assertFalse(limiter.accept(0, 0, 5001, 0));
        assertTrue(limiter.accept(10000, 10000, 5000, 0));
        assertTrue(limiter.accept(0, 0, 1000, 0));
        assertTrue(limiter.accept(50, 0, 1000, 0));
        assertFalse(limiter.accept(1, 1, 1000, 999_999_999L));
        assertTrue(limiter.accept(1, 1, 1000, 1_000_000_000L));
    }
}
