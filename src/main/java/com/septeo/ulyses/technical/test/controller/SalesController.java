package com.septeo.ulyses.technical.test.controller;

import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.entity.Vehicle;
import com.septeo.ulyses.technical.test.service.SalesService;
import com.septeo.ulyses.technical.test.service.VehicleService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/sales")
public class SalesController {

    @Autowired
    private SalesService salesService;

    @Autowired
    private VehicleService vehicleService;

    @GetMapping
    public ResponseEntity<Page<Sales>> getAllSales(@PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(salesService.getAllSales(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Sales> getSalesById(@PathVariable Long id) {
        return salesService.getSalesById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/brands/{id}")
    public ResponseEntity<List<Sales>> getSalesByBrandId(@PathVariable Long id) {
        return ResponseEntity.ok(salesService.getSalesByBrandId(id));
    }

    @GetMapping("/vehicles/{id}")
    public ResponseEntity<List<Sales>> getSalesByVehicleId(@PathVariable Long id) {
        return ResponseEntity.ok(salesService.getSalesByVehicleId(id));
    }

    @GetMapping("/vehicles/bestSelling")
    public ResponseEntity<List<Vehicle>> getBestSellingVehicles(@RequestParam(required = false) LocalDate start, @RequestParam(required = false) LocalDate end) {
        return ResponseEntity.ok(vehicleService.findBestSellingVehicles(Optional.ofNullable(start), Optional.ofNullable(end)));
    }
}
