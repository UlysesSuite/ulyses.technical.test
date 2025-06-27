package com.septeo.ulyses.technical.test.cache;

import lombok.Getter;

public class CacheEntry<T> {
    @Getter
    private final T data;
    private final long expireAtMillis;

    public CacheEntry(T data, long expireAtMillis) {
        this.data = data;
        this.expireAtMillis = expireAtMillis;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > expireAtMillis;
    }
}
