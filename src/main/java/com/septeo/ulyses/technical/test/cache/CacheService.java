package com.septeo.ulyses.technical.test.cache;

import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Service
public class CacheService {
    private final ConcurrentHashMap<String, CacheEntry<?>> cache = new ConcurrentHashMap<>();

    public <T> T getOrCompute(String key, long timeToLive, Supplier<T> supplier) {
        CacheEntry<?> cached = cache.get(key);
        if(cached != null && !cached.isExpired()) {
            return (T) cached.getValue();
        }

        synchronized (cache) {
            cached = cache.get(key);
            if(cached != null && !cached.isExpired()) {
                return (T) cached.getValue();
            }

            T value = supplier.get();
            cache.put(key, new CacheEntry<>(value, timeToLive));
            return value;
        }
    }
}
