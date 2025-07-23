package com.septeo.ulyses.technical.test.dto;

import com.septeo.ulyses.technical.test.entity.Vehicle;

public class VehicleSalesCount {
    private final Vehicle vehicle;
    private int salesCount;

    public VehicleSalesCount(Vehicle vehicle) {
        this.vehicle = vehicle;
        this.salesCount = 0;
    }

    public void incrementSales() {
        this.salesCount++;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public int getSalesCount() {
        return salesCount;
    }
}
