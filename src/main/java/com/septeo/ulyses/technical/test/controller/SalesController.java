package com.septeo.ulyses.technical.test.controller;

import com.septeo.ulyses.technical.test.dto.VehicleSalesCount;
import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.service.SalesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/sales")
public class SalesController {

    @Autowired
    private SalesService salesService;

    @GetMapping
    public ResponseEntity<List<Sales>> getAllSales(
            @RequestParam(value = "page", defaultValue = "0") int page) {
        return ResponseEntity.ok(salesService.getAllSales(page));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Sales> getSalesById(@PathVariable Long id) {
        return salesService.getSalesById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/brands/{brandId}")
    public ResponseEntity<List<Sales>> getSalesByBrandId(@PathVariable Long brandId) {
        return ResponseEntity.ok(salesService.getSalesByBrandId(brandId));
    }

    @GetMapping("/vehicles/{vehicleId}")
    public ResponseEntity<List<Sales>> getSalesByVehicleId(@PathVariable Long vehicleId) {
        return ResponseEntity.ok(salesService.getSalesByVehicleId(vehicleId));
    }

    /**
     * Get the top 5 best-selling vehicles, optionally filtered by start and end dates.
     *
     * @param startDate the optional start date for filtering sales (in ISO format)
     * @param endDate   the optional end date for filtering sales (in ISO format)
     * @return a list of the top 5 best-selling vehicles
     */
    @GetMapping("/vehicles/bestSelling")
    public ResponseEntity<List<VehicleSalesCount>> getBestSellingVehicles(
            @RequestParam(value = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(salesService.getBestSellingVehicles(startDate, endDate));
    }

}
