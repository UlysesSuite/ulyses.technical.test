package com.septeo.ulyses.technical.test.cache;

import java.time.Instant;

public class CacheTimedRecord<T> {
    private final T data;
    private final Instant expiresAt;

    public CacheTimedRecord(T data, long ttlMillis) {
        this.data = data;
        this.expiresAt = Instant.now().plusMillis(ttlMillis);
    }

    public boolean hasExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    public T getData() {
        return data;
    }
}
