package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.entity.Brand;
import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.entity.Vehicle;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for Sales operations.
 */
public interface SalesService {

    /**
     * Get all sales.
     *
     * @param pageable desired page configuration
     * @return a paged list of sales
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
     * Get all sales from a specific brand.
     *
     * @param id the ID of the brand
     * @return a list of sales, empty if not found
     */
    List<Sales> getSalesByBrandId(Long id);

    /**
     * Get all sales from a specific vehicle.
     *
     * @param id the ID of the vehicle
     * @return a list of sales, empty if not found
     */
    List<Sales> getSalesByVehicleId(Long id);

}
