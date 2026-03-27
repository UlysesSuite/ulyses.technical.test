package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.entity.Brand;
import com.septeo.ulyses.technical.test.entity.Vehicle;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Vehicle operations.
 */
public interface VehicleService {

    /**
     * Get all vehicles.
     *
     * @return a list of all vehicles
     */
    List<Vehicle> getAllVehicles();

    /**
     * Get a vehicle by its ID.
     *
     * @param id the ID of the vehicle to find
     * @return an Optional containing the vehicle if found, or empty if not found
     */
    Optional<Vehicle> getVehicleById(Long id);

    /**
     * Save a vehicle.
     *
     * @param vehicle the vehicle to save
     * @return the saved vehicle
     */
    Vehicle saveVehicle(Vehicle vehicle);

    /**
     * Delete a vehicle by its ID.
     *
     * @param id the ID of the vehicle to delete
     */
    void deleteVehicle(Long id);

    /**
     * Find the 5 best selling vehicles
     *
     * @param start optional, from which date should the search begin
     * @param end optional, at which date should the search end
     * @return A list of at most 5 vehicles ordered by sales count, empty list if none are found
     */
    List<Vehicle> findBestSellingVehicles(Optional<LocalDate> start, Optional<LocalDate> end);
}
