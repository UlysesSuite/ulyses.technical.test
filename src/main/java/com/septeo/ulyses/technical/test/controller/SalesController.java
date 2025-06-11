package com.septeo.ulyses.technical.test.controller;

import com.septeo.ulyses.technical.test.DTO.VehicleSalesDto;
import com.septeo.ulyses.technical.test.DTO.VehicleSalesInfo;
import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.service.SalesService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.septeo.ulyses.technical.test.utils.SortingUtils.findTopKVehicles;

@RestController
@RequestMapping("/api/sales")
public class SalesController {

    private static final int TOP_VEHICLES_COUNT = 5;
    @Autowired
    private SalesService salesService;

    @GetMapping
    public ResponseEntity<List<Sales>> getAllSales() {
        return ResponseEntity.ok(salesService.getAllSales());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Sales> getSalesById(@PathVariable Long id) {
        return salesService.getSalesById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // TODO: implement here your endpoints


    /**
     * Get all sales for a specific brand with pagination
     * @param brandId The id of the brand
     * @param page Optional page number (0-based), defaults to 0 if not provided
     * @return Paginated list of sales for the given brand
     */
    /**
     @GetMapping("/brands/{brandId}") public ResponseEntity<Map<String, Object>> getSalesByBrandId(
     @PathVariable Long brandId,
     @RequestParam(defaultValue = "0") int page) {

     int pageSize = 10;
     List<Sales> sales = salesService.findByBrandIdPaginated(brandId, page, pageSize);

     if (sales.isEmpty()) {
     return ResponseEntity.noContent().build();
     }

     // Create a response with pagination metadata
     Map<String, Object> response = new HashMap<>();
     response.put("sales", sales);
     response.put("currentPage", page);
     response.put("pageSize", pageSize);
     response.put("totalItems", salesService.countByBrandId(brandId));
     response.put("totalPages", (int) Math.ceil((double) salesService.countByBrandId(brandId) / pageSize));

     return ResponseEntity.ok(response);
     }

     /**
      * Get all sales for a specific vehicle with pagination
      * @param vehicleId The ID of the vehicle
     * @param page Optional page number (0-based), defaults to 0 if not provided
     * @return Paginated list of sales for the given vehicle
     */

    /*
    @GetMapping("/vehicles/{vehicleId}")
    public ResponseEntity<Map<String, Object>> getSalesByVehicleId(
            @PathVariable Long vehicleId,
            @RequestParam(defaultValue = "0") int page) {

        int pageSize = 10;
        List<Sales> sales = salesService.findByVehicleIdPaginated(vehicleId, page, pageSize);

        if (sales.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        // Create a response with pagination metadata
        Map<String, Object> response = new HashMap<>();
        response.put("sales", sales);
        response.put("currentPage", page);
        response.put("pageSize", pageSize);
        response.put("totalItems", salesService.countByVehicleId(vehicleId));
        response.put("totalPages", (int) Math.ceil((double) salesService.countByVehicleId(vehicleId) / pageSize));

        return ResponseEntity.ok(response);
    }






     */


    /**
     * Get all sales for a specific brand with pagination
     *
     * @param brandId The id of the brand
     * @param page    Optional page number (0-based), defaults to 0 if not provided
     * @param size    Optional page size, defaults to 10 if not provided
     * @return Paginated list of sales for the given brand with enhanced metadata
     */
    @GetMapping("/brands/{brandId}")
    public ResponseEntity<Map<String, Object>> getSalesByBrandId(
            @PathVariable Long brandId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {

        List<Sales> sales = salesService.findByBrandIdPaginated(brandId, page, size);

        if (sales.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        long totalItems = salesService.countByBrandId(brandId);
        int totalPages = (int) Math.ceil((double) totalItems / size);

        String baseUrl = request.getRequestURL().toString();

        // Create a response with enhanced pagination metadata
        Map<String, Object> response = new HashMap<>();
        response.put("sales", sales);
        response.put("pagination", createPaginationMap(page, size, totalItems, totalPages, baseUrl));

        return ResponseEntity.ok(response);
    }

    // TODO  i'll addd next and previos pages  links to the response
    //  to be more professional and dev-friendly

    /**
     * Get all sales for a specific vehicle with pagination
     *
     * @param vehicleId The ID of the vehicle
     * @param page      Optional page number (0-based), defaults to 0 if not provided
     * @param size      Optional page size, defaults to 10 if not provided
     * @return Paginated list of sales for the given vehicle with enhanced metadata
     */
    @GetMapping("/vehicles/{vehicleId}")
    public ResponseEntity<Map<String, Object>> getSalesByVehicleId(
            @PathVariable Long vehicleId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {

        List<Sales> sales = salesService.findByVehicleIdPaginated(vehicleId, page, size);

        if (sales.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        long totalItems = salesService.countByVehicleId(vehicleId);
        int totalPages = (int) Math.ceil((double) totalItems / size);

        String baseUrl = request.getRequestURL().toString();

        // Create a response with enhanced pagination metadata
        Map<String, Object> response = new HashMap<>();
        response.put("sales", sales);
        response.put("pagination", createPaginationMap(page, size, totalItems, totalPages, baseUrl));

        return ResponseEntity.ok(response);
    }

    /**
     * Creates an enhanced pagination metadata map
     */
    private Map<String, Object> createPaginationMap(int page, int size, long totalItems, int totalPages, String baseUrl) {
        Map<String, Object> pagination = new HashMap<>();

        pagination.put("currentPage", page);
        pagination.put("pageSize", size);
        pagination.put("totalItems", totalItems);
        pagination.put("totalPages", totalPages);
        pagination.put("isFirst", page == 0);
        pagination.put("isLast", page == totalPages - 1 || totalPages == 0);

        // Add links for navigation
        Map<String, String> links = new HashMap<>();
        if (page > 0) {
            links.put("first", baseUrl + "?page=0&size=" + size);
            links.put("prev", baseUrl + "?page=" + (page - 1) + "&size=" + size);
        }

        if (page < totalPages - 1) {
            links.put("next", baseUrl + "?page=" + (page + 1) + "&size=" + size);
            links.put("last", baseUrl + "?page=" + (totalPages - 1) + "&size=" + size);
        }

        pagination.put("links", links);

        return pagination;
    }


    /**
     * Get top 5 best-selling vehicles with optional date filtering
     * @param startDate Optional start date filter (yyyy-MM-dd)
     * @param endDate Optional end date filter (yyyy-MM-dd)
     * @return List of top 5 best-selling vehicles with sales count
     */
    /**
     * Get top 5 best-selling vehicles with optional date filtering
     * Uses custom sorting implementation for performance with large datasets
     */
    @GetMapping("/vehicles/bestSelling")
    public ResponseEntity<List<VehicleSalesDto>> getBestSellingVehicles(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {

        // Validate date range
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            return ResponseEntity.badRequest().build();
        }

        // Get all sales as required
        List<Sales> allSales = salesService.getAllSales();

        // Count sales per vehicle with date filtering
        Map<Long, VehicleSalesInfo> vehicleSalesMap = new HashMap<>();

        for (Sales sale : allSales) {
            // Apply date filter if provided
            if (startDate != null && sale.getSaleDate().isBefore(startDate)) {
                continue;
            }
            if (endDate != null && sale.getSaleDate().isAfter(endDate)) {
                continue;
            }

            Long vehicleId = sale.getVehicle().getId();
            vehicleSalesMap.computeIfAbsent(vehicleId, id ->
                    new VehicleSalesInfo(
                            vehicleId,
                            sale.getVehicle().getModel(),
                            sale.getBrand().getName()
                    )
            ).incrementCount();
        }

        // Convert to array for efficient sorting
        VehicleSalesInfo[] vehiclesArray = vehicleSalesMap.values().toArray(new VehicleSalesInfo[0]);

        // Use custom heap-based approach to find top 5 efficiently
        // This is O(n + k log k) where k=5, much better than full sort O(n log n)
        VehicleSalesInfo[] topVehicles = findTopKVehicles(vehiclesArray, TOP_VEHICLES_COUNT);

        // Convert to DTOs for response
        List<VehicleSalesDto> result = new ArrayList<>();
        for (VehicleSalesInfo vehicle : topVehicles) {
            if (vehicle != null) {
                result.add(vehicle.toDto());
            }
        }

        return ResponseEntity.ok(result);
    }


}
