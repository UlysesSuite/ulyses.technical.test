package com.septeo.ulyses.technical.test.repository;

import com.septeo.ulyses.technical.test.entity.Brand;
import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.entity.Vehicle;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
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
    public List<Sales> getSalesByBrandId(Long brandId) {
        String query = "SELECT s FROM Sales s WHERE s.brand.id = :brandId";
        return entityManager.createQuery(query, Sales.class)
                .setParameter("brandId", brandId)
                .getResultList();
    }

    @Override
    public List<Sales> getSalesByVehicleId(Long vehicleId) {
        String query = "SELECT s FROM Sales s WHERE s.vehicle.id = :vehicleId";
        return entityManager.createQuery(query, Sales.class)
                .setParameter("vehicleId", vehicleId)
                .getResultList();
    }

    @Override
    public List<Sales> getSalesByPageNumber(int pageNumber) {
        String query = "SELECT * FROM sales ORDER BY sale_date ASC LIMIT 10  OFFSET :pageNumber";
        return entityManager.createNativeQuery(query, Sales.class)
                .setParameter("pageNumber", pageNumber)
                .getResultList();
    }


    @Override
    public List<Integer> findSalesCountsPerVehicle() {
        String sql = """
        SELECT COUNT(*)       
        FROM   sales
        GROUP  BY vehicle_id
        """;
        List<?> raw = entityManager.createNativeQuery(sql).getResultList();
        List<Integer> counts = new ArrayList<>(raw.size());

        for (Object o : raw) {
            counts.add(((Number) o).intValue());
        }
        return counts.stream().sorted().toList();

    }

    @Override
    public List<Vehicle> findFiveTopSoldVehicles(int countForToppingSelect) {

        String sql = """
        SELECT v.*
        FROM   vehicles v
        WHERE (
            SELECT COUNT(*)
            FROM   sales s
            WHERE  s.vehicle_id = v.id
        ) >= ?1          
        """;

        return entityManager
                .createNativeQuery(sql, Vehicle.class)
                .setParameter(1, countForToppingSelect)
                .getResultList();
    }

}