package com.septeo.ulyses.technical.test.service;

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
    public List<Sales> getSalesByBrandId(Long brandId) {
        return salesRepository.getSalesByBrandId(brandId);
    }

    @Override
    public List<Sales> getSalesByVehicleId(Long vehicleId) {
        return salesRepository.getSalesByVehicleId(vehicleId);
    }

    @Override
    public List<Sales> getSalesByPageNumber(int pageNumber) {
        return salesRepository.getSalesByPageNumber(pageNumber);
    }

    private  int findDistinctFifthSalesCount() {
        List<Integer> raw = salesRepository.findSalesCountsPerVehicle();  // duplicates possible

        if (raw == null || raw.isEmpty()) return 0;

        Set<Integer> seen = new HashSet<>(raw.size()); // uniqueness filter
        int[] heap = new int[5];                       // fixed min-heap
        int   size = 0;

        for (int val : raw) {
            if (!seen.add(val)) continue;              // skip duplicates

            if (size < 5) {                            // fill heap
                heap[size] = val;
                siftUp(heap, size++);
            } else if (val > heap[0]) {                // better than root
                heap[0] = val;
                siftDown(heap, 0, 5);
            }
        }
        return heapSizeOrMin(heap, size);
    }

    private static int heapSizeOrMin(int[] heap, int size) {
        if (size == 0) return 0;
        return heap[0];
    }

    /* min-heap helpers */
    private static void siftUp(int[] h, int i) {
        while (i > 0) {
            int p = (i - 1) >> 1;
            if (h[i] >= h[p]) break;
            swap(h, i, p); i = p;
        }
    }
    private static void siftDown(int[] h, int i, int n) {
        for (;;) {
            int l = (i << 1) + 1, r = l + 1, s = i;
            if (l < n && h[l] < h[s]) s = l;
            if (r < n && h[r] < h[s]) s = r;
            if (s == i) break;
            swap(h, i, s); i = s;
        }
    }
    private static void swap(int[] h, int a, int b) {
        int t = h[a]; h[a] = h[b]; h[b] = t;
    }

    @Override
    public List<Vehicle> getFiveTopBestSellingVehicles(LocalDate startDate, LocalDate endDate) {
        int countForToppingSelect = this.findDistinctFifthSalesCount();
        return salesRepository.findFiveTopSoldVehicles(countForToppingSelect);
    }



}
