package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.dto.BestSellingVehicleDTO;
import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.repository.SalesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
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

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Sales> getAllSales(int page) {
        return salesRepository.findAll(page);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Sales> getSalesById(Long id) {
        return salesRepository.findById(id);
    }

    @Override
    public List<Sales> getSalesByBrand(Long brandId, int page) {
        return salesRepository.findByBrand(brandId, page);
    }

    @Override
    public List<Sales> getSalesByVehicle(Long vehicleId, int page) {
        return salesRepository.findSalesByVehicle(vehicleId, page);
    }

    @Override
    public List<BestSellingVehicleDTO> getBestSellingVehicles(LocalDate startDate, LocalDate endDate) {
        List<Sales> sales = salesRepository.findAll();
        Map<Long, Long> salesCount = new HashMap<>();
        for (Sales s : sales) {
            if (startDate != null && s.getSaleDate().isBefore(startDate)) continue;
            if (endDate != null && s.getSaleDate().isAfter(endDate)) continue;
            Long vehicleId = s.getVehicle().getId();
            salesCount.put(vehicleId, salesCount.getOrDefault(vehicleId, 0L) + 1);
        }
        PriorityQueue<BestSellingVehicleDTO> heap =
                new PriorityQueue<>(Comparator.comparingLong(BestSellingVehicleDTO::totalSales));
        for (Map.Entry<Long, Long> entry : salesCount.entrySet()) {
            BestSellingVehicleDTO dto =
                    new BestSellingVehicleDTO(entry.getKey(), entry.getValue());
            if (heap.size() < 5) {
                heap.add(dto);
            } else if (heap.peek().totalSales() < dto.totalSales()) {
                heap.poll();
                heap.add(dto);
            }
        }
        List<BestSellingVehicleDTO> unsortedResult = new ArrayList<>(heap);
        return sortedBestSellingVehicles(unsortedResult);
    }

    private List<BestSellingVehicleDTO> sortedBestSellingVehicles(List<BestSellingVehicleDTO> unsortedResult) {
        List<BestSellingVehicleDTO> sortedResult = new ArrayList<>();
        while (!unsortedResult.isEmpty()) {
            BestSellingVehicleDTO max = null;
            int index = -1;
            for (int i = 0; i < unsortedResult.size(); i++) {
                if (max == null || unsortedResult.get(i).totalSales() > max.totalSales()) {
                    max = unsortedResult.get(i);
                    index = i;
                }
            }
            sortedResult.add(max);
            unsortedResult.remove(index);
        }
        return sortedResult;
    }
}
