package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.repository.SalesRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of the SalesService interface.
 * This class provides the implementation for all sales-related operations.
 */
@Service
@Transactional(readOnly = false)
public class SalesServiceImpl implements SalesService {


    // define a const query to get sales by brand
    String SALES_BY_BRAND_QUERY = "SELECT s FROM Sales s WHERE s.brand.id = :brandId";
    @PersistenceContext
    private EntityManager entityManager;
    @Autowired
    private SalesRepository salesRepository;

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Sales> getAllSales() {
        return salesRepository.findAll();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Sales> getSalesById(Long id) {
        return salesRepository.findById(id);
    }

    @Override
    public List<Sales> getSalesByBrandId(Long brandId) {
        return salesRepository.findByBrandId(brandId);
    }

    @Override
    public List<Sales> findByVehicleId(Long vehicleId) {
        return salesRepository.findByVehicleId(vehicleId);
    }

    @Override
    public List<Sales> findAllPaginated(int page, int size) {
        Query query = entityManager.createQuery("SELECT s FROM Sales s");
        query.setFirstResult(page * size);
        query.setMaxResults(size);
        return query.getResultList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long countAll() {
        Query query = entityManager.createQuery("SELECT COUNT(s) FROM Sales s");
        return (long) query.getSingleResult();
    }

    @Override
    public List<Sales> findByBrandIdPaginated(Long brandId, int page, int size) {
        Query query = entityManager.createQuery("SELECT s FROM Sales s WHERE s.brand.id = :brandId");
        query.setParameter("brandId", brandId);
        query.setFirstResult(page * size);
        query.setMaxResults(size);
        return query.getResultList();
    }

    @Override
    public long countByBrandId(Long brandId) {
        Query query = entityManager.createQuery("SELECT COUNT(s) FROM Sales s WHERE s.brand.id = :brandId");
        query.setParameter("brandId", brandId);
        return (long) query.getSingleResult();
    }


    @Override
    public List<Sales> findByVehicleIdPaginated(Long vehicleId, int page, int size) {
        return salesRepository.findByVehicleIdPaginated(vehicleId, page, size);
    }

    @Override
    public long countByVehicleId(Long vehicleId) {
        return salesRepository.countByVehicleId(vehicleId);
    }

}
