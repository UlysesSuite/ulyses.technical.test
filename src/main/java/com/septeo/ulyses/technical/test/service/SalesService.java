package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.dto.VehicleSalesCount;
import com.septeo.ulyses.technical.test.entity.Sales;

import java.time.LocalDate;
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
    List<Sales> getAllSales(int page);

    /**
     * Get a sales by its ID.
     *
     * @param id the ID of the sales to find
     * @return an Optional containing the sales if found, or empty if not found
     */
    Optional<Sales> getSalesById(Long id);

    /**
     * Get sales by brand ID.
     *
     * @param brandId the ID of the brand to find sales for
     * @return a list of sales for the specified brand
     */
    List<Sales> getSalesByBrandId(Long brandId);

    /**
     * Get sales by vehicle ID.
     *
     * @param vehicleId the ID of the vehicle to find sales for
     * @return a list of sales for the specified vehicle
     */
    List<Sales> getSalesByVehicleId(Long vehicleId);

    /**
     * Get the top 5 best-selling vehicles, optionally filtered by start and end dates.
     *
     * @param startDate the optional start date for filtering sales (in ISO format)
     * @param endDate   the optional end date for filtering sales (in ISO format)
     * @return a list of the top 5 best-selling vehicles
     */
    List<VehicleSalesCount> getBestSellingVehicles(LocalDate startDate, LocalDate endDate);

}
