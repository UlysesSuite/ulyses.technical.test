package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.cache.SimpleCache;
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
    
    
    // TTL: 5 minutes (customize as needed)
    private final SimpleCache<List<Brand>> allBrandsCache = new SimpleCache<>(5 * 60 * 1000);
    private final SimpleCache<Optional<Brand>> brandByIdCache = new SimpleCache<>(5 * 60 * 1000);

    
    @Override
    public List<Brand> getAllBrands() {
        return allBrandsCache.getOrLoad("all", brandRepository::findAll);
    }

    @Override
    public Optional<Brand> getBrandById(Long id) {
        return brandByIdCache.getOrLoad("brand_" + id, () -> brandRepository.findById(id));
    }
    
    
    

    /**
     * {@inheritDoc}
     **/
    /*
    @Override
    public List<Brand> getAllBrands() {
        return brandRepository.findAll();
    }
    */

    /**
     * {@inheritDoc}
     **/
    /*
    @Override
    public Optional<Brand> getBrandById(Long id) {
        return brandRepository.findById(id);
    }
    */
    
    
    
    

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
