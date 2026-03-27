package com.septeo.ulyses.technical.test.repository;

import com.septeo.ulyses.technical.test.entity.Brand;
import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.entity.Vehicle;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of the SalesRepository interface.
 * This class provides the implementation for all sales-related operations.
 */
@Repository
public class SalesRepositoryImpl implements SalesRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<Sales> findAll(Pageable pageable) {
        String stringQuery = "SELECT s FROM Sales s ORDER BY s.id DESC"; // Most recent sales first
        TypedQuery<Sales> query = entityManager.createQuery(stringQuery, Sales.class);
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());
        List<Sales> results = query.getResultList();

        String stringCountQuery = "SELECT COUNT(s) FROM Sales s";
        Long total = (Long) entityManager.createQuery(stringCountQuery).getSingleResult();
        return new PageImpl<>(results, pageable, total);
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
    public List<Sales> findByBrandId(Long id) {
        String stringQuery = "SELECT s FROM Sales s WHERE s.brand.id = :brandId";
        TypedQuery<Sales> query = entityManager.createQuery(stringQuery, Sales.class);
        query.setParameter("brandId", id);

        return (List<Sales>) query.getResultList();
    }

    @Override
    public List<Sales> findByVehicleId(Long id) {
        String stringQuery = "SELECT s FROM Sales s WHERE s.vehicle.id = :vehicleId";
        TypedQuery<Sales> query = entityManager.createQuery(stringQuery, Sales.class);
        query.setParameter("vehicleId", id);

        return (List<Sales>) query.getResultList();
    }
}
