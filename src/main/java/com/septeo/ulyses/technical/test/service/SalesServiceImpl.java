package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.entity.Vehicle;
import com.septeo.ulyses.technical.test.repository.SalesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementation of the SalesService interface.
 * This class provides the implementation for all sales-related operations.
 */
@Service
@Transactional(readOnly = false)
public class SalesServiceImpl implements SalesService {

    @Autowired
    private SalesRepository salesRepository; 
    private static final int PAGE_SIZE = 10;

    @Override
    public List<Sales> getAllSalesPaginated(int page) {
        return salesRepository.findSalesPaginated(page, PAGE_SIZE);
    }
    
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<Sales> getAllSales() {
        return salesRepository.findAll();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Sales> getSalesById(Long id) {
        return salesRepository.findById(id);
    }

    
    @Override
    public List<Sales> getSalesByBrandId(Long brandId) {
        return salesRepository.findByBrandId(brandId);
    }

    @Override
    public List<Sales> getSalesByVehicleId(Long vehicleId) {
        return salesRepository.findByVehicleId(vehicleId);
    }
    
    
    
    
    @Override
    public List<Vehicle> getTopBestSellingVehicles(LocalDate startDate, LocalDate endDate) {
        List<Sales> allSales = salesRepository.findAll();

        // Filter by dates if provided
        List<Sales> filteredSales = new ArrayList<>();
        for (Sales sale : allSales) {
            LocalDate saleDate = sale.getSaleDate();
            if ((startDate == null || !saleDate.isBefore(startDate)) &&
                (endDate == null || !saleDate.isAfter(endDate))) {
                filteredSales.add(sale);
            }
        }

        // Count sales per vehicle
        Map<Long, VehicleSalesCount> vehicleCountMap = new HashMap<>();
        for (Sales sale : filteredSales) {
            Long vehicleId = sale.getVehicle().getId();
            vehicleCountMap.putIfAbsent(vehicleId, new VehicleSalesCount(sale.getVehicle(), 0));
            vehicleCountMap.get(vehicleId).increment();
        }

        // Extract counts into a list
        List<VehicleSalesCount> counts = new ArrayList<>(vehicleCountMap.values());

        // Manually sort top 5 using selection sort-style logic
        List<Vehicle> top5 = new ArrayList<>();
        for (int i = 0; i < 5 && i < counts.size(); i++) {
            int maxIndex = i;
            for (int j = i + 1; j < counts.size(); j++) {
                if (counts.get(j).count > counts.get(maxIndex).count) {
                    maxIndex = j;
                }
            }
            // Swap
            if (i != maxIndex) {
                VehicleSalesCount temp = counts.get(i);
                counts.set(i, counts.get(maxIndex));
                counts.set(maxIndex, temp);
            }
            top5.add(counts.get(i).vehicle);
        }

        return top5;
    }
    
    
    private static class VehicleSalesCount {
        Vehicle vehicle;
        int count;

        VehicleSalesCount(Vehicle vehicle, int count) {
            this.vehicle = vehicle;
            this.count = count;
        }

        void increment() {
            this.count++;
        }
    }

}
