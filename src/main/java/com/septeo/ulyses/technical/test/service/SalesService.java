package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.entity.Sales;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Sales operations.
 */
public interface SalesService {

    /**
     * Get all sales.
     *
     * @return a list of all sales
     */
    List<Sales> getAllSales();

    /**
     * Get a sales by its ID.
     *
     * @param id the ID of the sales to find
     * @return an Optional containing the sales if found, or empty if not found
     */
    Optional<Sales> getSalesById(Long id);


    //TODO  GET SALES BY BRAND

    /**
     * Get sales by brand.
     * * @param brand the Brand entity to find sales for
     */
    List<Sales> getSalesByBrandId(Long brandId);

    /**
     * Get paginated sales by brand ID
     *
     * @param brandId The ID of the brand
     * @param page    The page number (0-based)
     * @param size    The page size
     * @return List of sales for the given brand with pagination
     */
    List<Sales> findByBrandIdPaginated(Long brandId, int page, int size);

    /**
     * Count all sales for a specific brand
     *
     * @param brandId The ID of the brand
     * @return The total number of sales for the brand
     */
    long countByBrandId(Long brandId);

    List<Sales> findByVehicleId(Long vehicleId);

    // add pagination to sales
    List<Sales> findAllPaginated(int page, int size);

    List<Sales> findByVehicleIdPaginated(Long vehicleId, int page, int size);

    long countByVehicleId(Long vehicleId);

    long countAll();
}
