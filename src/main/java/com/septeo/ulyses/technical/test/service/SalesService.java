package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.entity.Brand;
import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.entity.Vehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Sales operations.
 */
public interface SalesService {
    /**
     * Find all sales.
     *
     * @return a list of all sales
     */

    List<Sales> findAll();
    /**
     * Get all sales.
     *
     * @return a list of all sales
     *
     */
    Page<Sales> getAllSales(Pageable pageable);

    /**
     * Get a sales by its ID.
     *
     * @param id the ID of the sales to find
     * @return an Optional containing the sales if found, or empty if not found
     */
    Optional<Sales> getSalesById(Long id);
    /**
     * Save a sales entity.
     *
     * @param sales the sales entity to save
     * @return the saved sales entity
     */
    List<Sales> getSalesByBrand(Long brandId);
    /**
     * Get sales by vehicle ID.
     *
     * @param vehicleId the ID of the vehicle to find sales for
     * @return a list of sales associated with the specified vehicle
     */
    List<Sales> getSalesByVehicle(Long vehicleId);

    /**
     * Get the top N best-selling vehicles within an optional date range.
     *
     * @param topCount number of top selling vehicles to return
     * @param startDate optional start date for filtering
     * @param endDate optional end date for filtering
     * @return list of top N best-selling vehicles
     */
    List<Vehicle> getBestSellingVehicles(int topCount, LocalDate startDate, LocalDate endDate);
}
