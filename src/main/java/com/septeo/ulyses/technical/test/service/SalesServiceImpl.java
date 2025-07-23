package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.dto.VehicleSalesCount;
import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.entity.Vehicle;
import com.septeo.ulyses.technical.test.repository.SalesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;

/**
 * Implementation of the SalesService interface.
 * This class provides the implementation for all sales-related operations.
 */
@Service
@Transactional(readOnly = false)
public class SalesServiceImpl implements SalesService {

    @Autowired
    private SalesRepository salesRepository;

    @Override
    public List<Sales> findAll() {
        return salesRepository.findAll();
    }

    /**
     * {@inheritDoc}
     */

    @Override
    public Page<Sales> getAllSales(Pageable pageable) {
        return salesRepository.findAll(pageable);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Sales> getSalesById(Long id) {
        return salesRepository.findById(id);
    }

    @Override
    public List<Sales> getSalesByBrand(Long brandId) {
        return salesRepository.findByBrandId(brandId);
    }

    @Override
    public List<Sales> getSalesByVehicle(Long vehicleId) {
        return salesRepository.findByVehicleId(vehicleId);
    }

    @Override
    public List<Vehicle> getBestSellingVehicles(int topCount, LocalDate startDate, LocalDate endDate) {
        List<Sales> allSales = findAll();
        Map<Long, VehicleSalesCount> vehicleSalesMap = new HashMap<>();

        // Count sales per vehicle
        for (Sales sale : allSales) {
            if (isWithinDateRange(sale.getSaleDate(), startDate, endDate)) {
                vehicleSalesMap.computeIfAbsent(sale.getVehicle().getId(),
                                k -> new VehicleSalesCount(sale.getVehicle()))
                        .incrementSales();
            }
        }

        // Use min-heap to get top N
        PriorityQueue<VehicleSalesCount> topVehicles = new PriorityQueue<>(topCount,
                (a, b) -> Integer.compare(a.getSalesCount(), b.getSalesCount()));

        for (VehicleSalesCount count : vehicleSalesMap.values()) {
            if (topVehicles.size() < topCount) {
                topVehicles.offer(count);
            } else if (count.getSalesCount() > topVehicles.peek().getSalesCount()) {
                topVehicles.poll();
                topVehicles.offer(count);
            }
        }


        List<Vehicle> result = new ArrayList<>(topCount);
        while (!topVehicles.isEmpty()) {
            result.add(0, topVehicles.poll().getVehicle());
        }

        return result;
    }

    private boolean isWithinDateRange(LocalDate date, LocalDate startDate, LocalDate endDate) {
        if (startDate != null && date.isBefore(startDate)) {
            return false;
        }
        return endDate == null || !date.isAfter(endDate);
    }

}
