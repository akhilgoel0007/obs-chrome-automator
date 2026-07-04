package com.obs.utils;

public final class Wait {
    private Wait() {
    }

    public static void forSeconds(int seconds) {
        sleepMillis((long) seconds * 1000);
    }

    public static void sleepMillis(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Thread interrupted while sleeping", e);
        }
    }
}