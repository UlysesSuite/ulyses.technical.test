package com.septeo.ulyses.technical.test.cache;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Service
public class CacheService {
    private static final Logger logger = LoggerFactory.getLogger(CacheService.class);
    // Default expiration time in seconds (5 minutes)
    private static final long DEFAULT_EXPIRATION_SECONDS = 300;
    // ConcurrentHashMap for thread safety
    private final Map<String, CacheEntry<?>> cache = new ConcurrentHashMap<>();

    /**
     * Gets a value from the cache or computes it if not present or expired
     *
     * @param key               Cache key
     * @param supplier          Function to compute the value if not in cache
     * @param expirationSeconds Time to live in seconds
     * @return The cached or computed value
     */
    public <T> T get(String key, Supplier<T> supplier, long expirationSeconds) {
        // Check if the cache contains the key and if the entry is not expired
        if (cache.containsKey(key)) {
            CacheEntry<T> entry = (CacheEntry<T>) cache.get(key);

            if (!entry.isExpired()) {
                logger.debug("Cache hit for key: {}", key);
                return entry.getValue();
            } else {
                logger.debug("Cache entry expired for key: {}", key);
            }
        } else {
            logger.debug("Cache miss for key: {}", key);
        }

        // Use computeIfAbsent for atomic get-or-compute operation
        return (T) cache.compute(key, (k, existingEntry) -> {
            // Get the new value from the supplier
            T value = supplier.get();
            // Create a new cache entry with the specified expiration time
            return new CacheEntry<>(value, LocalDateTime.now().plusSeconds(expirationSeconds));
        }).getValue();
    }

    /**
     * Gets a value from the cache with default expiration time
     */
    public <T> T get(String key, Supplier<T> supplier) {
        return get(key, supplier, DEFAULT_EXPIRATION_SECONDS);
    }

    /**
     * Invalidates a cache entry
     */
    public void invalidate(String key) {
        cache.remove(key);
        logger.debug("Cache entry invalidated for key: {}", key);
    }

    /**
     * Invalidates all cache entries
     */
    public void invalidateAll() {
        cache.clear();
        logger.debug("All cache entries invalidated");
    }

    /**
     * Cache entry with value and expiration time
     */
    private static class CacheEntry<T> {
        private final T value;
        private final LocalDateTime expirationTime;

        public CacheEntry(T value, LocalDateTime expirationTime) {
            this.value = value;
            this.expirationTime = expirationTime;
        }

        public T getValue() {
            return value;
        }

        public boolean isExpired() {
            return LocalDateTime.now().isAfter(expirationTime);
        }
    }
}