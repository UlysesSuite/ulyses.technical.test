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
     * Find sales by brand ID.
     *
     * @param brandId the ID of the brand to find sales for
     * @return a list of sales associated with the specified brand
     */
    List<Sales> findByBrandId(Long brandId);

    // TODO GET SALES BY VEHICLE

    /**
     * Find sales by vehicle ID.
     *
     * @param vehicleId the ID of the vehicle to find sales for
     * @return a list of sales associated with the specified vehicle
     */
    List<Sales> findByVehicleId(Long vehicleId);


    List<Sales> findAllPaginated(int page, int size);

    List<Sales> findByBrandIdPaginated(Long brandId, int page, int size);

    long countByBrandId(Long brandId);

    List<Sales> findByVehicleIdPaginated(Long vehicleId, int page, int size);

    long countByVehicleId(Long vehicleId);
}
