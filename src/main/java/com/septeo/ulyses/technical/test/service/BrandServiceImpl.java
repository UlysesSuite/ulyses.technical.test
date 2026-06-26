package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.cache.CacheService;
import com.septeo.ulyses.technical.test.entity.Brand;
import com.septeo.ulyses.technical.test.repository.BrandRepository;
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

    private static final long CACHE_TTL = 60_000;

    @Autowired
    private BrandRepository brandRepository;

    @Autowired
    private CacheService cacheService;

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Brand> getAllBrands() {
        return cacheService.getOrCompute(
                "brands_all",
                CACHE_TTL,
                brandRepository::findAll
        );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Brand> getBrandById(Long id) {
        return cacheService.getOrCompute(
                "brands"+id,
                CACHE_TTL,
                () -> brandRepository.findById(id)
        );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Brand saveBrand(Brand brand) {
        return brandRepository.save(brand);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteBrand(Long id) {
        brandRepository.deleteById(id);
    }
}
