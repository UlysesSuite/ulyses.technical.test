package com.septeo.ulyses.technical.test.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * DTO for vehicle sales response
 */

@Data
@AllArgsConstructor
public class VehicleSalesDto {
    private final Long vehicleId;
    private final String model;
    private final String brandName;
    private final Long salesCount;


    // Getters
    public Long getVehicleId() {
        return vehicleId;
    }

    public String getModel() {
        return model;
    }

    public String getBrandName() {
        return brandName;
    }

    public Long getSalesCount() {
        return salesCount;
    }
}