package com.zaremate.tsa_anticheat;

final class ClickReportLimiter {
    private static final long SECOND = 1_000_000_000L;
    private long credit = 3 * SECOND;
    private long last;

    boolean accept(int left, int right, int millis, long now) {
        if (left < 0 || right < 0 || left > 10_000 || right > 10_000
                || millis < 1000 || millis > 5000) return false;
        if (credit < 3 * SECOND) credit = Math.min(3 * SECOND, credit + (now - last));
        last = now;
        if (credit < SECOND) return false;
        credit -= SECOND;
        return true;
    }
}
