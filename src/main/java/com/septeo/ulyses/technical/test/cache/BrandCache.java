package com.septeo.ulyses.technical.test.cache;

import com.septeo.ulyses.technical.test.entity.Brand;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Component
public class BrandCache {

    private static final long CACHE_DURATION_MS = 5 * 60 * 1000; // 5 minutos

    private final ConcurrentHashMap<String, CacheEntry<List<Brand>>> listCache = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, CacheEntry<Brand>> singleCache = new ConcurrentHashMap<>();

    private static final String KEY_ALL_BRANDS = "allBrands";

    // Cache para lista completa
    public List<Brand> getOrLoadAllBrands(Supplier<List<Brand>> supplier) {
        CacheEntry<List<Brand>> entry = listCache.get(KEY_ALL_BRANDS);
        if (entry != null && !entry.isExpired()) {
            return entry.getData();
        }

        synchronized (KEY_ALL_BRANDS) {
            entry = listCache.get(KEY_ALL_BRANDS);
            if (entry != null && !entry.isExpired()) {
                return entry.getData();
            }
            List<Brand> data = supplier.get();
            listCache.put(KEY_ALL_BRANDS, new CacheEntry<>(data, System.currentTimeMillis() + CACHE_DURATION_MS));
            return data;
        }
    }

    // Cache para Brand individual por ID
    public Optional<Brand> getOrLoadBrandById(Long id, Supplier<Optional<Brand>> supplier) {
        CacheEntry<Brand> entry = singleCache.get(id);
        if (entry != null && !entry.isExpired()) {
            return Optional.of(entry.getData());
        }

        synchronized (id.toString().intern()) {
            entry = singleCache.get(id);
            if (entry != null && !entry.isExpired()) {
                return Optional.of(entry.getData());
            }
            Optional<Brand> brandOpt = supplier.get();
            brandOpt.ifPresent(brand -> singleCache.put(id, new CacheEntry<>(brand, System.currentTimeMillis() + CACHE_DURATION_MS)));
            return brandOpt;
        }
    }
}

