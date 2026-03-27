package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.entity.Brand;
import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.entity.Vehicle;
import com.septeo.ulyses.technical.test.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.mockito.stubbing.Answer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class VehicleServiceImplTest {

    @Mock
    private SalesService salesService;

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private VehicleServiceImpl vehicleService;

    private Brand brand;

    @BeforeEach
    void setUp() {
        brand = new Brand(1L, "Toyota", "Toyota description", new ArrayList<>());
    }

    private Sales createSale(Vehicle vehicle, LocalDate saleDate) {
        Sales sale = new Sales();
        sale.setId(1L);
        sale.setVehicle(vehicle);
        sale.setBrand(brand);
        sale.setSaleDate(saleDate);
        sale.setPrice(BigDecimal.valueOf(25000));
        return sale;
    }

    private Vehicle createVehicle(Long id, String model) {
        Vehicle vehicle = new Vehicle();
        vehicle.setId(id);
        vehicle.setModel(model);
        vehicle.setYear("2024");
        vehicle.setColor("Red");
        vehicle.setBrand(brand);
        return vehicle;
    }

    private Answer<Page<Sales>> createSinglePageAnswer(List<Sales> sales) {
        return new Answer<Page<Sales>>() {
            private AtomicInteger count = new AtomicInteger(0);
            @Override
            public Page<Sales> answer(InvocationOnMock invocation) throws Throwable {
                if (count.getAndIncrement() == 0) {
                    return new PageImpl<>(sales);
                }
                return new PageImpl<>(Collections.emptyList());
            }
        };
    }

    @Test
    void findBestSellingVehicles_noSales_returnsEmptyList() {
        Page<Sales> emptyPage = new PageImpl<>(Collections.emptyList());
        when(salesService.getAllSales(any(Pageable.class))).thenReturn(emptyPage);

        List<Vehicle> result = vehicleService.findBestSellingVehicles(Optional.empty(), Optional.empty());

        assertTrue(result.isEmpty());
    }

    @Test
    void findBestSellingVehicles_singleSale_returnsOneVehicle() {
        Vehicle vehicle = createVehicle(1L, "Corolla");
        Sales sale = createSale(vehicle, LocalDate.of(2024, 1, 15));
        when(salesService.getAllSales(any(Pageable.class))).thenAnswer(createSinglePageAnswer(List.of(sale)));

        List<Vehicle> result = vehicleService.findBestSellingVehicles(Optional.empty(), Optional.empty());

        assertEquals(1, result.size());
        assertEquals(vehicle, result.get(0));
    }

    @Test
    void findBestSellingVehicles_moreThanFiveVehicles_returnsTop5() {
        List<Vehicle> vehicles = List.of(
            createVehicle(1L, "Model1"),
            createVehicle(2L, "Model2"),
            createVehicle(3L, "Model3"),
            createVehicle(4L, "Model4"),
            createVehicle(5L, "Model5"),
            createVehicle(6L, "Model6"),
            createVehicle(7L, "Model7")
        );

        List<Sales> sales = new ArrayList<>();
        sales.add(createSale(vehicles.get(0), LocalDate.now()));
        sales.add(createSale(vehicles.get(1), LocalDate.now()));
        sales.add(createSale(vehicles.get(2), LocalDate.now()));
        sales.add(createSale(vehicles.get(3), LocalDate.now()));
        sales.add(createSale(vehicles.get(4), LocalDate.now()));
        sales.add(createSale(vehicles.get(5), LocalDate.now()));
        sales.add(createSale(vehicles.get(6), LocalDate.now()));
        sales.add(createSale(vehicles.get(0), LocalDate.now()));
        sales.add(createSale(vehicles.get(1), LocalDate.now()));
        sales.add(createSale(vehicles.get(2), LocalDate.now()));
        sales.add(createSale(vehicles.get(3), LocalDate.now()));
        sales.add(createSale(vehicles.get(4), LocalDate.now()));

        when(salesService.getAllSales(any(Pageable.class))).thenAnswer(createSinglePageAnswer(sales));

        List<Vehicle> result = vehicleService.findBestSellingVehicles(Optional.empty(), Optional.empty());

        assertEquals(5, result.size());
    }

    @Test
    void findBestSellingVehicles_withStartDate_filtersCorrectly() {
        LocalDate startDate = LocalDate.of(2024, 6, 1);
        Vehicle vehicle = createVehicle(1L, "Corolla");

        Sales saleBefore = createSale(vehicle, LocalDate.of(2024, 5, 15));
        Sales saleAfter = createSale(vehicle, LocalDate.of(2024, 7, 1));

        when(salesService.getAllSales(any(Pageable.class))).thenAnswer(createSinglePageAnswer(List.of(saleBefore, saleAfter)));

        List<Vehicle> result = vehicleService.findBestSellingVehicles(Optional.of(startDate), Optional.empty());

        assertEquals(1, result.size());
    }

    @Test
    void findBestSellingVehicles_startAndEndDateSame_includesSalesOnThatDate() {
        LocalDate sameDate = LocalDate.of(2024, 6, 15);
        Vehicle vehicle = createVehicle(1L, "Corolla");

        Sales saleOnDate = createSale(vehicle, sameDate);

        when(salesService.getAllSales(any(Pageable.class))).thenAnswer(createSinglePageAnswer(List.of(saleOnDate)));

        List<Vehicle> result = vehicleService.findBestSellingVehicles(Optional.of(sameDate), Optional.of(sameDate));

        assertEquals(1, result.size());
    }

    @Test
    void findBestSellingVehicles_salesOnExactEndDate_includedInRange() {
        LocalDate endDate = LocalDate.of(2024, 6, 30);
        Vehicle vehicle = createVehicle(1L, "Corolla");

        Sales saleOnEndDate = createSale(vehicle, LocalDate.of(2024, 6, 30));

        when(salesService.getAllSales(any(Pageable.class))).thenAnswer(createSinglePageAnswer(List.of(saleOnEndDate)));

        List<Vehicle> result = vehicleService.findBestSellingVehicles(Optional.empty(), Optional.of(endDate));

        assertEquals(1, result.size());
    }

    @Test
    void findBestSellingVehicles_salesOnExactStartDate_includedInRange() {
        LocalDate startDate = LocalDate.of(2024, 6, 1);
        Vehicle vehicle = createVehicle(1L, "Corolla");

        Sales saleOnStartDate = createSale(vehicle, LocalDate.of(2024, 6, 1));

        when(salesService.getAllSales(any(Pageable.class))).thenAnswer(createSinglePageAnswer(List.of(saleOnStartDate)));

        List<Vehicle> result = vehicleService.findBestSellingVehicles(Optional.of(startDate), Optional.empty());

        assertEquals(1, result.size());
    }

    @Test
    void findBestSellingVehicles_dateRangeExcludesOutOfBoundsSales() {
        LocalDate startDate = LocalDate.of(2024, 3, 1);
        LocalDate endDate = LocalDate.of(2024, 5, 31);
        Vehicle vehicle = createVehicle(1L, "Corolla");

        List<Sales> sales = List.of(
            createSale(vehicle, LocalDate.of(2024, 2, 28)),
            createSale(vehicle, LocalDate.of(2024, 3, 1)),
            createSale(vehicle, LocalDate.of(2024, 4, 15)),
            createSale(vehicle, LocalDate.of(2024, 5, 31)),
            createSale(vehicle, LocalDate.of(2024, 6, 1))
        );

        when(salesService.getAllSales(any(Pageable.class))).thenAnswer(createSinglePageAnswer(sales));

        List<Vehicle> result = vehicleService.findBestSellingVehicles(Optional.of(startDate), Optional.of(endDate));

        assertEquals(1, result.size());
    }

    @Test
    void findBestSellingVehicles_withEndDate_filtersCorrectly() {
        LocalDate endDate = LocalDate.of(2024, 6, 30);
        Vehicle vehicle = createVehicle(1L, "Corolla");

        Sales saleBefore = createSale(vehicle, LocalDate.of(2024, 5, 15));
        Sales saleAfter = createSale(vehicle, LocalDate.of(2024, 7, 1));

        when(salesService.getAllSales(any(Pageable.class))).thenAnswer(createSinglePageAnswer(List.of(saleBefore, saleAfter)));

        List<Vehicle> result = vehicleService.findBestSellingVehicles(Optional.empty(), Optional.of(endDate));

        assertEquals(1, result.size());
    }
}
