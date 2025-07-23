package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.entity.Brand;
import com.septeo.ulyses.technical.test.repository.BrandRepository;
import com.septeo.ulyses.technical.test.utils.SimpleCache;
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

    private final SimpleCache<List<Brand>> allBrandsCache = new SimpleCache<>(15 * 60 * 1000);
    private final SimpleCache<Brand> singleBrandCache =     new SimpleCache<>(15 * 60 * 1000);

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Brand> getAllBrands() {

        return allBrandsCache.getOrCompute("all", () -> brandRepository.findAll());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Brand> getBrandById(Long id) {
        Brand brand = singleBrandCache.getOrCompute("brand_" + id, () -> brandRepository.findById(id).orElse(null));
        return Optional.ofNullable(brand);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Brand saveBrand(Brand brand) {
        Brand saved = brandRepository.save(brand);
        allBrandsCache.clear();
        singleBrandCache.evict("brand_" + saved.getId());
        return saved;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteBrand(Long id) {
        brandRepository.deleteById(id);
        allBrandsCache.clear();
        singleBrandCache.evict("brand_" + id);
    }
}
