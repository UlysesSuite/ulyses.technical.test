package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.dto.VehicleSalesStats;
import com.septeo.ulyses.technical.test.entity.Brand;
import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.entity.Vehicle;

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
    List<Sales> getAllSales();

    /**
     * Get a sales by its ID.
     *
     * @param id the ID of the sales to find
     * @return an Optional containing the sales if found, or empty if not found
     */
    Optional<Sales> getSalesById(Long id);
    List<Sales> getSalesByPage(int page, int size);
    Optional<List<Sales>> getSalesByBrandId(Long brandId);
    Optional<List<Sales>> getSalesByVehicleId(Long vehicleId);
    List<VehicleSalesStats> getTop5BestSellingVehicles(LocalDate startDate, LocalDate endDate);

}
