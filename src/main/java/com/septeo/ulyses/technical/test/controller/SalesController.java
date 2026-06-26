package com.septeo.ulyses.technical.test.controller;

import com.septeo.ulyses.technical.test.dto.BestSellingVehicleDTO;
import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.service.SalesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/sales")
public class SalesController {

    @Autowired
    private SalesService salesService;

    @GetMapping
    public ResponseEntity<List<Sales>> getAllSales(
            @RequestParam(defaultValue = "0") int page
    ) {
        return ResponseEntity.ok(salesService.getAllSales(page));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Sales> getSalesById(@PathVariable Long id) {
        return salesService.getSalesById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/brands/{brandId}")
    public ResponseEntity<List<Sales>> getSalesByBrand(
            @PathVariable Long brandId,
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(salesService.getSalesByBrand(brandId, page));
    }

    @GetMapping("/vehicles/{vehicleId}")
    public ResponseEntity<List<Sales>> getSalesByVehicle(
            @PathVariable Long vehicleId,
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(salesService.getSalesByVehicle(vehicleId, page));
    }

    @GetMapping("/vehicles/bestSelling")
    public ResponseEntity<List<BestSellingVehicleDTO>> bestSellingVehicles(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate
    ) {
        return ResponseEntity.ok(salesService.getBestSellingVehicles(startDate, endDate));
    }
}
