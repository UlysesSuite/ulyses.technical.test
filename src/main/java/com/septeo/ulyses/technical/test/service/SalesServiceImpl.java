package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.dto.VehicleSalesDto;
import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.entity.Vehicle;
import com.septeo.ulyses.technical.test.repository.SalesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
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
    private final Integer PAGE_SIZE = 10;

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
    public Page<Sales> getAllSalesPaged(int pageNumber) {
        int fromIndex = pageNumber * PAGE_SIZE;
        int toIndex = fromIndex + PAGE_SIZE;

        List<Sales> allSales = salesRepository.findAll();

        if (fromIndex >= allSales.size()) {
            return new PageImpl<>(List.of(), PageRequest.of(pageNumber, PAGE_SIZE), allSales.size());
        }

        List<Sales> pageContent = allSales.subList(fromIndex, toIndex);
        return new PageImpl<>(pageContent, PageRequest.of(pageNumber, PAGE_SIZE), allSales.size());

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
    public List<VehicleSalesDto> getTop5BestSellingVehicles(String startDateStr, String endDateStr) {
        List<Sales> allSales = salesRepository.findAll();

        LocalDate startDate = (startDateStr != null) ? LocalDate.parse(startDateStr) : LocalDate.MIN;
        LocalDate endDate = (endDateStr != null) ? LocalDate.parse(endDateStr) : LocalDate.MAX;

        Map<Vehicle, Integer> salesCountMap = new HashMap<>();
        for (Sales sale : allSales) {
            LocalDate saleDate = sale.getSaleDate();
            if ((saleDate.isEqual(startDate) || saleDate.isAfter(startDate)) &&
                    (saleDate.isEqual(endDate) || saleDate.isBefore(endDate))) {
                salesCountMap.merge(sale.getVehicle(), 1, Integer::sum);
            }
        }

        List<Map.Entry<Vehicle, Integer>> entries = new ArrayList<>(salesCountMap.entrySet());
        mergeSort(entries);

        List<VehicleSalesDto> top5 = new ArrayList<>();
        for (int i = 0; i < Math.min(5, entries.size()); i++) {
            Map.Entry<Vehicle, Integer> entry = entries.get(i);
            top5.add(new VehicleSalesDto(entry.getKey(), entry.getValue()));
        }
        return top5;
    }

    private <T extends Comparable<T>> void mergeSort(List<Map.Entry<Vehicle, Integer>> list) {
        if (list.size() < 2) return;

        int mid = list.size() / 2;
        List<Map.Entry<Vehicle, Integer>> left = new ArrayList<>(list.subList(0, mid));
        List<Map.Entry<Vehicle, Integer>> right = new ArrayList<>(list.subList(mid, list.size()));

        mergeSort(left);
        mergeSort(right);

        merge(list, left, right);
    }

    private <T extends Comparable<T>> void merge(List<Map.Entry<Vehicle, Integer>> list,
                                                 List<Map.Entry<Vehicle, Integer>> left,
                                                 List<Map.Entry<Vehicle, Integer>> right) {
        int i = 0, j = 0, k = 0;

        while (i < left.size() && j < right.size()) {
            if (left.get(i).getValue() >= right.get(j).getValue()) {
                list.set(k++, left.get(i++));
            } else {
                list.set(k++, right.get(j++));
            }
        }

        while (i < left.size()) {
            list.set(k++, left.get(i++));
        }
        while (j < right.size()) {
            list.set(k++, right.get(j++));
        }
    }

}
