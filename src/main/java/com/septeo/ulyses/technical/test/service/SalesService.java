package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.dto.BestSellingVehicleDTO;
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
     * @param page the page number to show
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
     * Get all sales by brand.
     *
     * @param brandId the brand id
     * @param page the page number to show
     * @return a list of all sales
     */
    List<Sales> getSalesByBrand(Long brandId, int page);

    /**
     * Get all sales by vehicles.
     *
     * @param vehicleId the vehicle id
     * @param page the page number to show
     * @return a list of all sales
     */
    List<Sales> getSalesByVehicle(Long vehicleId, int page);

    /**
     * Get top five best-selling vehicles
     *
     * @param startDate the date to start from
     * @param endDate the end date of the period
     * @return a list of top 5 selling vehicles.
     */
    List<BestSellingVehicleDTO> getBestSellingVehicles(LocalDate startDate, LocalDate endDate);
}
