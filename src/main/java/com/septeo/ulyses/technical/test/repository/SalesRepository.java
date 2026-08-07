package com.septeo.ulyses.technical.test.repository;

import com.septeo.ulyses.technical.test.entity.Sales;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Sales entity.
 */
@Repository
public interface SalesRepository {
    /**
     * Find all sales.
     *
     * @param page the page number to show
     * @return a list of all sales
     */
    List<Sales> findAll(int page);

    /**
     * Find all sales.
     *
     * @return a list of all sales
     */
    List<Sales> findAll();

    /**
     * Find a sale by its ID.
     *
     * @param id the ID of the sale to find
     * @return an Optional containing the sale if found, or empty if not found
     */
    Optional<Sales> findById(Long id);

    /**
     * Get sales by brand
     *
     * @param brandId the brand id
     * @param page the page number to show
     * @return a list of sales
     */
    List<Sales> findByBrand(Long brandId, int page);

    /**
     * Get sales by vehicle
     *
     * @param vehicleId the vehicle id
     * @param page the page number to show
     * @return a list of sales
     */
    List<Sales> findSalesByVehicle(Long vehicleId, int page);
}
