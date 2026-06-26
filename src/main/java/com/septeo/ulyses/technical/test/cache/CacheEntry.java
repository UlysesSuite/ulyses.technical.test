package com.septeo.ulyses.technical.test.cache;

public class CacheEntry<T> {
    private final T value;
    private final long expirationTime;

    public CacheEntry(T value, long expirationTime) {
        this.value = value;
        this.expirationTime = System.currentTimeMillis() + expirationTime;
    }

    public T getValue() {
        return value;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > expirationTime;
    }
}
