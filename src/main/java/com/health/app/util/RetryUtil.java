package com.health.app.util;

import com.health.app.exception.ValidationException;

import java.util.function.Supplier;

public class RetryUtil {

    private RetryUtil() {}

    public static <T> T retry(int maxAttempts, long delayMs, Supplier<T> operation) {
        ValidationException lastException = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return operation.get();
            } catch (ValidationException e) {
                lastException = e;
                if (attempt < maxAttempts) {
                    try {
                        Thread.sleep(delayMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new ValidationException("Retry interrupted");
                    }
                }
            }
        }
        throw lastException != null ? lastException : new ValidationException("Operation failed after " + maxAttempts + " attempts");
    }
}
