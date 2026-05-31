package com.septeo.ulyses.technical.test.repository;

import com.septeo.ulyses.technical.test.entity.Sales;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Sales entity.
 */
@Repository
public interface SalesRepository {

    /**
     * Find all sales with pagination.
     *
     * @param page the page number (0-based)
     * @param size the number of items per page
     * @return a list of sales for the specified page
     */
    List<Sales> findAll(int page, int size);

    /**
     * Find a sale by its ID.
     *
     * @param id the ID of the sale to find
     * @return an Optional containing the sale if found, or empty if not found
     */
    Optional<Sales> findById(Long id);

    /**
     * Find sales by brand ID.
     *
     * @param brandId the ID of the brand to find sales for
     * @return a list of sales for the specified brand
     */
    List<Sales> findByBrandId(Long brandId);

    /**
     * Find sales by vehicle ID.
     *
     * @param vehicleId the ID of the vehicle to find sales for
     * @return a list of sales for the specified vehicle
     */
    List<Sales> findByVehicleId(Long vehicleId);

    /**
     * Find sales within a specified date range.
     *
     * @param startDate the start date of the range
     * @param endDate   the end date of the range
     * @return a list of sales that occurred within the specified date range
     */
    List<Sales> findByDateRage(LocalDate startDate, LocalDate endDate);

}
