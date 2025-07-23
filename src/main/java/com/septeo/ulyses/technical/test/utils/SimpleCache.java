package com.septeo.ulyses.technical.test.utils;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

public class SimpleCache<T> {
    private static class CacheEntry<T> {
        final T value;
        final long expiryTimeMillis;
        CacheEntry(T value, long expiryTimeMillis) {
            this.value = value;
            this.expiryTimeMillis = expiryTimeMillis;
        }
        boolean isExpired() {
            return Instant.now().toEpochMilli() > expiryTimeMillis;
        }
    }

    private final Map<String, CacheEntry<T>> cache = new ConcurrentHashMap<>();
    private final Map<String, ReentrantLock> locks = new ConcurrentHashMap<>();
    private final long ttlMillis;

    public SimpleCache(long ttlMillis) {
        this.ttlMillis = ttlMillis;
    }

    public T getOrCompute(String key, Supplier<T> supplier) {
        CacheEntry<T> entry = cache.get(key);
        if (entry != null && !entry.isExpired()) {
            return entry.value;
        }
        ReentrantLock lock = locks.computeIfAbsent(key, k -> new ReentrantLock());
        lock.lock();
        try {
            entry = cache.get(key);
            if (entry != null && !entry.isExpired()) {
                return entry.value;
            }
            T value = supplier.get();
            if (value != null) {
                cache.put(key, new CacheEntry<>(value, Instant.now().toEpochMilli() + ttlMillis));
            }
            return value;
        } finally {
            lock.unlock();
        }
    }

    public void evict(String key) {
        cache.remove(key);
    }

    public void clear() {
        cache.clear();
    }
}