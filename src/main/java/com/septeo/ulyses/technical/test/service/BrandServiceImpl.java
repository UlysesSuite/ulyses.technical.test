package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.cache.CacheService;
import com.septeo.ulyses.technical.test.config.CacheConfig;
import com.septeo.ulyses.technical.test.entity.Brand;
import com.septeo.ulyses.technical.test.repository.BrandRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of the BrandService interface.
 * This class provides the implementation for all brand-related operations.
 */
@Service
@Transactional(readOnly = false)
public class BrandServiceImpl implements BrandService {

    private static final Logger log = LoggerFactory.getLogger(BrandServiceImpl.class);
    // Cache key constants
    private static final String BRAND_ALL_CACHE_KEY = "brand:all";
    private static final String BRAND_BY_ID_CACHE_KEY_PREFIX = "brand:id:";
    private final CacheService cacheService;
    private final CacheConfig.CacheProperties cacheProperties;
    private BrandRepository brandRepository;

    @Autowired
    public BrandServiceImpl(BrandRepository brandRepository,
                            CacheService cacheService,
                            CacheConfig.CacheProperties cacheProperties) {
        this.brandRepository = brandRepository;
        this.cacheService = cacheService;
        this.cacheProperties = cacheProperties;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Brand> getAllBrands() {
        return brandRepository.findAll();
    }

    /**
     * {@inheritDoc}
     * This method retrieves a brand by its ID,
     * using caching to improve performance.
     */
    @Override
    public Optional<Brand> getBrandById(Long id) {
        String cacheKey = BRAND_BY_ID_CACHE_KEY_PREFIX + id;
        return cacheService.get(cacheKey,
                () -> brandRepository.findById(id),
                cacheProperties.getBrandExpirationSeconds());
    }


    /**
     * {@inheritDoc}
     * Saves a brand and invalidates related caches.
     */
    @Override
    @Transactional(readOnly = false)
    public Brand saveBrand(Brand brand) {
        Brand savedBrand = brandRepository.save(brand);
        invalidateBrandCaches(savedBrand.getId());
        return savedBrand;
    }


    /**
     * Invalidates all brand-related caches when a brand is modified or deleted.
     */
    private void invalidateBrandCaches(Long id) {
        // Invalidate the list cache
        cacheService.invalidate(BRAND_ALL_CACHE_KEY);

        // Invalidate the specific brand cache
        cacheService.invalidate(BRAND_BY_ID_CACHE_KEY_PREFIX + id);
    }


    /**
     * {@inheritDoc}
     * Deletes a brand and invalidates related caches.
     */
    @Override
    @Transactional(readOnly = false)
    public void deleteBrand(Long id) {
        brandRepository.deleteById(id);
        invalidateBrandCaches(id);
    }
}
