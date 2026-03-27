package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.entity.Vehicle;

import java.util.Comparator;
import java.util.Optional;

public class VehicleRankingStats {

    public record VehicleSalesStats(Vehicle vehicle, Long salesCount) {}

    public static class VehicleSalesStatsComparator implements Comparator<VehicleSalesStats> {

        @Override
        public int compare(VehicleSalesStats arg0, VehicleSalesStats arg1) {
            long first = Optional.ofNullable(arg0.salesCount()).orElse(0L);
            long second = Optional.ofNullable(arg1.salesCount()).orElse(0L);
            return Long.compare(second, first);
        }
    }
}
