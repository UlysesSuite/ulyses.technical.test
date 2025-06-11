package com.septeo.ulyses.technical.test.DTO;

/**
 * Internal class to track vehicle sales information
 */
public class VehicleSalesInfo {
    final Long vehicleId;
    final String model;
    final String brandName;
    public int count;

    public VehicleSalesInfo(Long vehicleId, String model, String brandName) {
        this.vehicleId = vehicleId;
        this.model = model;
        this.brandName = brandName;
        this.count = 0;
    }

    public void incrementCount() {
        this.count++;
    }

    public VehicleSalesDto toDto() {
        return new VehicleSalesDto(vehicleId, model, brandName, (long) count);
    }
}
