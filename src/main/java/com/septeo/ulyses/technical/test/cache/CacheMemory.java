package com.septeo.ulyses.technical.test.cache;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public class CacheMemory <K, V> {
    private final ConcurrentHashMap<K, CacheTimedRecord<V>> storage = new ConcurrentHashMap<>();
    private final int timeToLiveMs;

    public CacheMemory(int timeToLiveMs) {
        this.timeToLiveMs = timeToLiveMs;
    }
    public V fetch(K key, Supplier<V> dataLoader) {
        CacheTimedRecord<V> record = storage.compute(key, (k, existing) -> {
            if (existing != null && !existing.hasExpired()) {
                return existing;
            }

            V freshData = dataLoader.get();
            return (freshData == null) ? null : new CacheTimedRecord<>(freshData, timeToLiveMs);
        });

        return record != null ? record.getData() : null;
    }

    public void remove(K key) {
        storage.remove(key);
    }

    public void reset() {
        storage.clear();
    }

    public void purgeExpired() {
        storage.entrySet().removeIf(e -> e.getValue().hasExpired());
    }
}