package com.septeo.ulyses.technical.test.config;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Supplier;

public class ExpiringCache<K, V> {

    private final ConcurrentMap<K, Entry<V>> store = new ConcurrentHashMap<>();
    private final long ttlMillis;

    public ExpiringCache(long ttlMillis) {
        this.ttlMillis = ttlMillis;
    }

    public V get(K key, Supplier<V> loader) {
        long now = System.currentTimeMillis();
        return this.get(key, loader, now);
    }

    public V get(K key, Supplier<V> loader, long now) {
        Entry<V> entry = store.compute(key, (k, current) -> {
            if (current != null && !current.isExpired(now)) {
                return current;
            }
            return new Entry<>(loader.get(), now + ttlMillis);
        });
        return entry.value;
    }

    public void invalidate(K key) {
        store.remove(key);
    }

    private static class Entry<V> {
        private final V value;
        private final long expiresAtMillis;

        public Entry(V value, long expiresAtMillis) {
            this.value = value;
            this.expiresAtMillis = expiresAtMillis;
        }

        public boolean isExpired(long nowMillis) {
            return nowMillis >= expiresAtMillis;
        }
    }

}
