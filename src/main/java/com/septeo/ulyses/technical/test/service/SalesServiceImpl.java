package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.dto.VehicleSalesCount;
import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.entity.Vehicle;
import com.septeo.ulyses.technical.test.repository.SalesRepository;
import com.septeo.ulyses.technical.test.util.TopKSelector;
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

    private static final int PAGE_SIZE = 10;
    private static final int TOP_SELLING_LIMIT = 5;

    @Autowired
    private SalesRepository salesRepository;

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Sales> getAllSales(int page) {
        return salesRepository.findAll(page, PAGE_SIZE);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Sales> getSalesById(Long id) {
        return salesRepository.findById(id);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Sales> getSalesByBrandId(Long brandId) {
        return salesRepository.findByBrandId(brandId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Sales> getSalesByVehicleId(Long vehicleId) {
        return salesRepository.findByVehicleId(vehicleId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<VehicleSalesCount> getBestSellingVehicles(LocalDate startDate, LocalDate endDate) {
        List<Sales> sales = salesRepository.findByDateRage(startDate, endDate);
        List<VehicleSalesCount> aggregated = groupSalesByVehicle(sales);
        return TopKSelector.selectTopK(aggregated, TOP_SELLING_LIMIT);
    }

    private List<VehicleSalesCount> groupSalesByVehicle(List<Sales> sales) {
        Map<Long, VehicleSalesCount> countsByVehicles = new HashMap<>();
        for (Sales sale : sales) {
            Vehicle vehicle = sale.getVehicle();
            if (vehicle == null || vehicle.getId() == null) {
                continue;
            }
            VehicleSalesCount entry = countsByVehicles.get(vehicle.getId());
            if (entry == null) {
                countsByVehicles.put(vehicle.getId(), new VehicleSalesCount(vehicle, 1L));
            } else {
                countsByVehicles.put(vehicle.getId(), new VehicleSalesCount(vehicle, entry.getSalesCount() + 1));
            }
        }
        return new ArrayList<>(countsByVehicles.values());
    }

}
