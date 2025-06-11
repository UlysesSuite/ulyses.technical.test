package com.septeo.ulyses.technical.test.dto;


import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class CacheEntry<T> {
    private final T value;
    private final long timestamp;
}
