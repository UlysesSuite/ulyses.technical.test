package com.septeo.ulyses.technical.test.infra;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class RCache {

    private static final long DEFAULT_TTL_MILLIS = 30 * 60 * 1000;
    private static final long CIRCUIT_BREAKER_RESET_MILLIS = 60 * 60 * 1000;
    private static final int MAX_RETRIES = 3;

    private static final ConcurrentHashMap<String, CacheEntry> cache = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, CircuitBreaker> circuitBreakers = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Thread> inProgress = new ConcurrentHashMap<>();
    private static final ReentrantLock lock = new ReentrantLock();

    private static class CacheEntry {
        private final Object value;
        private final boolean isNull;
        private volatile long expirationTime;

        CacheEntry(Object value, boolean isNull, long ttlMillis) {
            this.value = value;
            this.isNull = isNull;
            refreshExpiration(ttlMillis);
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expirationTime;
        }

        void refreshExpiration(long ttlMillis) {
            expirationTime = System.currentTimeMillis() + ttlMillis;
        }

        Object getValue() {
            return value;
        }

        boolean isNull() {
            return isNull;
        }
    }

    private static class CircuitBreaker {
        private int failureCount = 0;
        private volatile long lastFailureTime = 0;
        private volatile boolean open = false;

        synchronized boolean isOpen() {
            if (open && System.currentTimeMillis() - lastFailureTime > CIRCUIT_BREAKER_RESET_MILLIS) {
                open = false;
                failureCount = 0;
            }
            return open;
        }

        synchronized void recordSuccess() {
            failureCount = 0;
            open = false;
        }

        synchronized void recordFailure() {
            failureCount++;
            lastFailureTime = System.currentTimeMillis();
            if (failureCount >= MAX_RETRIES) {
                open = true;
            }
        }

        synchronized void reset() {
            failureCount = 0;
            open = false;
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> Optional<T> getOrCompute(
            String cacheKey,
            long ttlMillis,
            SupplierWithException<T> supplier) {

        ttlMillis = ttlMillis > 0 ? ttlMillis : DEFAULT_TTL_MILLIS;

        CacheEntry existing = cache.get(cacheKey);
        if (existing != null && !existing.isExpired()) {
            existing.refreshExpiration(ttlMillis);
            if (existing.isNull()) {
                return Optional.empty();
            }
            return Optional.of((T) existing.getValue());
        }

        Thread currentThread = Thread.currentThread();
        Thread existingThread = inProgress.putIfAbsent(cacheKey, currentThread);
        if (existingThread != null && existingThread != currentThread) {
            while (inProgress.containsKey(cacheKey)) {
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            CacheEntry entry = cache.get(cacheKey);
            if (entry != null && !entry.isExpired()) {
                entry.refreshExpiration(ttlMillis);
                if (entry.isNull()) {
                    return Optional.empty();
                }
                return Optional.of((T) entry.getValue());
            }
        }

        try {
            CircuitBreaker breaker = circuitBreakers.computeIfAbsent(cacheKey, k -> new CircuitBreaker());
            if (breaker.isOpen()) {
                throw new CacheException("Circuit breaker is open for cache key: " + cacheKey);
            }

            Exception lastException = null;
            for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
                try {
                    Optional<T> result = supplier.get();

                    cache.put(cacheKey, new CacheEntry(
                            result.orElse(null),
                            !result.isPresent(),
                            ttlMillis
                    ));
                    breaker.recordSuccess();
                    return result;

                } catch (Exception e) {
                    lastException = e;
                    try {
                        Thread.sleep(100 * attempt);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            }

            breaker.recordFailure();
            throw new CacheException("All retries failed for cache key: " + cacheKey, lastException);
        } finally {
            inProgress.remove(cacheKey);
        }
    }

    public static <T> Optional<T> getOrCompute(
            String cacheKey,
            SupplierWithException<T> supplier) {
        return getOrCompute(cacheKey, DEFAULT_TTL_MILLIS, supplier);
    }

    public static boolean containsValid(String cacheKey) {
        CacheEntry entry = cache.get(cacheKey);
        return entry != null && !entry.isExpired();
    }

    public static void evict(String cacheKey) {
        cache.remove(cacheKey);
        CircuitBreaker breaker = circuitBreakers.get(cacheKey);
        if (breaker != null) {
            breaker.reset();
        }
    }

    public static void evictAll() {
        cache.clear();
        circuitBreakers.values().forEach(CircuitBreaker::reset);
        circuitBreakers.clear();
    }

    @SuppressWarnings("unchecked")
    public static <T> Optional<T> get(String cacheKey) {
        CacheEntry entry = cache.get(cacheKey);
        if (entry == null || entry.isExpired()) {
            return Optional.empty();
        }
        if (entry.isNull()) {
            return Optional.empty();
        }
        return Optional.of((T) entry.getValue());
    }

    @FunctionalInterface
    public interface SupplierWithException<T> {
        Optional<T> get() throws Exception;
    }

    public static class CacheException extends RuntimeException {
        public CacheException(String message) {
            super(message);
        }

        public CacheException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
