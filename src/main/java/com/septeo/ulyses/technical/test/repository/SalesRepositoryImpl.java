package com.septeo.ulyses.technical.test.repository;

import com.septeo.ulyses.technical.test.entity.Sales;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of the SalesRepository interface.
 * This class provides the implementation for all sales-related operations.
 */
@Repository
public class SalesRepositoryImpl implements SalesRepository {

    //Default value
    public static final int SIZE = 10;
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Sales> findAll(int page) {
        String stringQuery = "SELECT s FROM Sales s";
        Query query = entityManager.createQuery(stringQuery);
        query.setFirstResult(page * SIZE);
        query.setMaxResults(SIZE);
        return query.getResultList();
    }

    @Override
    public List<Sales> findAll() {
        String stringQuery = "SELECT s FROM Sales s";
        Query query = entityManager.createQuery(stringQuery);
        return query.getResultList();
    }

    @Override
    public Optional<Sales> findById(Long id) {
        String stringQuery = "SELECT s FROM Sales s WHERE s.id = :id";
        Query query = entityManager.createQuery(stringQuery);
        query.setParameter("id", id);

        try {
            return Optional.of((Sales) query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Sales> findByBrand(Long brandId, int page) {
        String brandQuery = "SELECT s FROM Sales s WHERE s.brand.id = :brandId";
        Query query = entityManager.createQuery(brandQuery);
        query.setParameter("brandId", brandId);
        query.setFirstResult(page * SIZE);
        query.setMaxResults(SIZE);
        return query.getResultList();
    }

    @Override
    public List<Sales> findSalesByVehicle(Long vehicleId, int page) {
        String vehicleQuery = "SELECT s FROM Sales s WHERE s.vehicle.id = :vehicleId";
        Query query = entityManager.createQuery(vehicleQuery);
        query.setParameter("vehicleId", vehicleId);
        query.setFirstResult(page * SIZE);
        query.setMaxResults(SIZE);
        return query.getResultList();
    }
}
