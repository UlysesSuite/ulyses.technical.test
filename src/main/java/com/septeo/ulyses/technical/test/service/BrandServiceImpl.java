package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.cache.CacheMemory;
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

    @Autowired
    private BrandRepository brandRepository;
    private final CacheMemory<String, List<Brand>> cacheAllBrands = new CacheMemory<>(60 * 1000);
    private final CacheMemory<Long, Brand> cacheSingleBrand= new CacheMemory<>(60 * 1000);

    @Override
    public List<Brand> getAllBrands() {
        return cacheAllBrands.fetch("ALL", brandRepository::findAll);
    }

    @Override
    public Optional<Brand> getBrandById(Long brandId) {
        Brand cached = cacheSingleBrand.fetch(brandId, () -> brandRepository.findById(brandId).orElse(null));
        return Optional.ofNullable(cached);
    }

    @Override
    public Brand saveBrand(Brand brand) {
        Brand saved = brandRepository.save(brand);
        cacheAllBrands.reset();
        cacheSingleBrand.remove(saved.getId());
        return saved;
    }

    @Override
    public void deleteBrand(Long id) {
        brandRepository.deleteById(id);
        cacheAllBrands.reset();
        cacheSingleBrand.remove(id);
    }
}
