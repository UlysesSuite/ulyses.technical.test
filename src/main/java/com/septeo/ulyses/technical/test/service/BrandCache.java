package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.dto.CacheEntry;
import com.septeo.ulyses.technical.test.entity.Brand;
import com.septeo.ulyses.technical.test.repository.BrandRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class BrandCache {
    private final ConcurrentHashMap<String, CacheEntry<List<Brand>>> cache = new ConcurrentHashMap<>();
    private final long ttlMillis = 5 * 60 * 1000;

    @Autowired
    private BrandRepository brandRepository;

    public List<Brand> getBrands() {
        String cacheKey = "allBrands";

        CacheEntry<List<Brand>> entry = cache.get(cacheKey);

        if (entry != null && !isExpired(entry)) {
            return entry.getValue();
        }

        synchronized (this) {
            entry = cache.get(cacheKey);
            if (entry == null || isExpired(entry)) {
                List<Brand> freshData = brandRepository.findAll();
                cache.put(cacheKey, new CacheEntry<>(freshData, System.currentTimeMillis()));
                System.out.println("[CACHE] Returning cached brands.");
                return freshData;
            } else {
                return entry.getValue();
            }
        }
    }

    private boolean isExpired(CacheEntry<?> entry) {
        return System.currentTimeMillis() - entry.getTimestamp() > ttlMillis;
    }
}
