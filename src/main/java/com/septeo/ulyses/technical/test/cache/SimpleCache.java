package com.septeo.ulyses.technical.test.cache;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public class SimpleCache<T> {

    private static class CacheEntry<V> {
        final V value;
        final long expiryTime;

        CacheEntry(V value, long expiryTime) {
            this.value = value;
            this.expiryTime = expiryTime;
        }
    }

    private final Map<String, CacheEntry<T>> cache = new ConcurrentHashMap<>();
    private final long ttlMillis;

    public SimpleCache(long ttlMillis) {
        this.ttlMillis = ttlMillis;
    }

    public T getOrLoad(String key, Supplier<T> supplier) {
        CacheEntry<T> entry = cache.get(key);

        long now = Instant.now().toEpochMilli();
        if (entry == null || now > entry.expiryTime) {
            synchronized (this) {
                // Recheck inside synchronized block (double-checked locking)
                entry = cache.get(key);
                if (entry == null || now > entry.expiryTime) {
                    T newValue = supplier.get();
                    long expiry = now + ttlMillis;
                    cache.put(key, new CacheEntry<>(newValue, expiry));
                    return newValue;
                }
            }
        }

        return entry.value;
    }

    public void clear(String key) {
        cache.remove(key);
    }

    public void clearAll() {
        cache.clear();
    }
}
