package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.dto.VehicleSalesStats;
import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.entity.Vehicle;
import com.septeo.ulyses.technical.test.repository.SalesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

/**
 * Implementation of the SalesService interface.
 * This class provides the implementation for all sales-related operations.
 */
@Service
@Transactional(readOnly = false)
public class SalesServiceImpl implements SalesService {

    @Autowired
    private SalesRepository salesRepository;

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
    public List<Sales> getSalesByPage(int page, int size) {
        return salesRepository.findPaginated(page, size);
    }

    @Override
    public Optional<List<Sales>> getSalesByBrandId(Long brandId) {
        return salesRepository.findByBrandId(brandId);
    }

    @Override
    public Optional<List<Sales>> getSalesByVehicleId(Long vehicleId) {
        return salesRepository.findByVehicleId(vehicleId);
    }

    @Override
    public List<VehicleSalesStats> getTop5BestSellingVehicles(LocalDate startDate, LocalDate endDate) {

        List<Sales> allSales = salesRepository.findAll();
        List<Sales> filteredSales = new ArrayList<>();

        for (Sales sale : allSales) {
            LocalDate saleDate = sale.getSaleDate();
            boolean afterStart = startDate == null || !saleDate.isBefore(startDate);
            boolean beforeEnd = endDate == null || !saleDate.isAfter(endDate);
            if (afterStart && beforeEnd) {
                filteredSales.add(sale);
            }
        }

        Map<Vehicle, Integer> salesCountMap = new HashMap<>();
        for (Sales sale : filteredSales) {
            Vehicle vehicle = sale.getVehicle();
            salesCountMap.put(vehicle, salesCountMap.getOrDefault(vehicle, 0) + 1);
        }

        List<VehicleSalesStats> statsList = new ArrayList<>();
        for (Map.Entry<Vehicle, Integer> entry : salesCountMap.entrySet()) {
            statsList.add(new VehicleSalesStats(entry.getKey(), entry.getValue()));
        }

        for (int i = 0; i < statsList.size(); i++) {
            for (int j = 0; j < statsList.size() - 1 - i; j++) {
                if (statsList.get(j).getSalesCount() < statsList.get(j + 1).getSalesCount()) {
                    VehicleSalesStats temp = statsList.get(j);
                    statsList.set(j, statsList.get(j + 1));
                    statsList.set(j + 1, temp);
                }
            }
        }

        return statsList.subList(0, Math.min(5, statsList.size()));
    }

}
