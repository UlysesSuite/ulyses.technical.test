package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.dto.VehicleSalesDto;
import com.septeo.ulyses.technical.test.entity.Sales;
import org.springframework.data.domain.Page;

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
     * Get all sales.
     *
     * @param page the page we want to collect
     * @return a list of the 10 sales of the page
     */
    Page<Sales> getAllSalesPaged(int page);

    /**
     * Get a sales by its ID.
     *
     * @param id the ID of the sales to find
     * @return an Optional containing the sales if found, or empty if not found
     */
    Optional<Sales> getSalesById(Long id);

    List<Sales> getSalesByBrandId(Long brandId);

    List<Sales> getSalesByVehicleId(Long vehicleId);

    List<VehicleSalesDto> getTop5BestSellingVehicles(String startDate, String endDate);

}
