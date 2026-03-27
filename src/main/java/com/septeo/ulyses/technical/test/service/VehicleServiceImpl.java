package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.entity.Brand;
import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.entity.Vehicle;
import com.septeo.ulyses.technical.test.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.LinkedHashMap;
import java.util.PriorityQueue;
import java.util.stream.Collectors;

/**
 * Implementation of the VehicleService interface.
 * This class provides the implementation for all vehicle-related operations.
 */
@Service
@Transactional(readOnly = false)
public class VehicleServiceImpl implements VehicleService {

    @Autowired
    private SalesService salesService;

    @Autowired
    private VehicleRepository vehicleRepository;

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Vehicle> getVehicleById(Long id) {
        return vehicleRepository.findById(id);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Vehicle saveVehicle(Vehicle vehicle) {
        return vehicleRepository.save(vehicle);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteVehicle(Long id) {
        vehicleRepository.deleteById(id);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Vehicle> findBestSellingVehicles(Optional<LocalDate> start, Optional<LocalDate> end) {
        final int topSize = 5;
        final int pageSize = 100; // TODO look for optimal batch size
        LinkedHashMap<Vehicle, Long> vehicleSales = new LinkedHashMap<>(); // Different vehicles with same sales count, can appear in different order
        boolean pendingPages = true;
        Pageable currentPage = Pageable.ofSize(pageSize);
        // Count sales
        while (pendingPages) {
            Page<Sales> currentBatch = salesService.getAllSales(currentPage);
            currentBatch.stream()
                .filter(s -> s.getVehicle() != null)
                .filter(s -> start.isEmpty() || !start.get().isAfter(s.getSaleDate())) // Reversed boolean operation to include equal date
                .filter(s -> end.isEmpty() || !end.get().isBefore(s.getSaleDate())) // Reversed boolean operation to include equal date
                .forEach( sale -> {
                    vehicleSales.compute(sale.getVehicle(), (k, v) -> (v == null) ? 1 : v + 1);
                });

            currentPage = currentPage.next();
            pendingPages = currentBatch.hasContent();
        }

        PriorityQueue<VehicleRankingStats.VehicleSalesStats> topVehicles = new PriorityQueue<>(5, new VehicleRankingStats.VehicleSalesStatsComparator());
        // Sort vehicles by sales
        vehicleSales.forEach((vehicle, salesCount) -> {
            VehicleRankingStats.VehicleSalesStats vehicleSalesStats = new VehicleRankingStats.VehicleSalesStats(vehicle, salesCount);
            topVehicles.offer(vehicleSalesStats);
        });

        List<VehicleRankingStats.VehicleSalesStats> tempTop5 = new ArrayList<>(topSize);
        for (int i = 0; i < topSize && !topVehicles.isEmpty(); i++) {
            tempTop5.add(topVehicles.poll());
        }
        return tempTop5.stream()
            .map(VehicleRankingStats.VehicleSalesStats::vehicle)
            .collect(Collectors.toList());
    }
}
