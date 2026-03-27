package com.septeo.ulyses.technical.test.controller;

import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.service.SalesService;
import com.septeo.ulyses.technical.test.service.VehicleService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = SalesController.class)
@Import(com.septeo.ulyses.technical.test.config.SecurityConfig.class)
class SalesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SalesService salesService;

    @MockitoBean
    private VehicleService vehicleService;

    private Sales testSale;

    @BeforeEach
    void setUp() {
        testSale = new Sales();
        List<Sales> salesList = List.of(testSale);
        Page<Sales> salesPage = new PageImpl<>(salesList, PageRequest.of(0, 10), 1);

        when(salesService.getAllSales(any())).thenReturn(salesPage);
        when(salesService.getSalesById(1L)).thenReturn(Optional.of(testSale));
        when(salesService.getSalesByBrandId(1L)).thenReturn(salesList);
        when(salesService.getSalesByVehicleId(1L)).thenReturn(salesList);
    }

    @Test
    void getAllSales_returnsOk() throws Exception {
        mockMvc.perform(get("/api/sales"))
                .andExpect(status().isOk());
    }

    @Test
    void getSalesById_existing_returnsOk() throws Exception {
        mockMvc.perform(get("/api/sales/1"))
                .andExpect(status().isOk());
    }

    @Test
    void getSalesByBrandId_existing_returnsOk() throws Exception {
        mockMvc.perform(get("/api/sales/brands/1"))
                .andExpect(status().isOk());
    }

    @Test
    void getSalesByBrandId_notFound_returnsEmpty() throws Exception {
        when(salesService.getSalesByBrandId(999L)).thenReturn(List.of());

        mockMvc.perform(get("/api/sales/brands/999"))
                .andExpect(status().isOk())
                .andExpect(content().string("[]"));
    }

    @Test
    void getSalesByVehicleId_existing_returnsOk() throws Exception {
        mockMvc.perform(get("/api/sales/vehicles/1"))
                .andExpect(status().isOk());
    }

    @Test
    void getSalesByVehicleId_notFound_returnsEmpty() throws Exception {
        when(salesService.getSalesByVehicleId(999L)).thenReturn(List.of());

        mockMvc.perform(get("/api/sales/vehicles/999"))
                .andExpect(status().isOk())
                .andExpect(content().string("[]"));
    }

    @Test
    void getAllSales_noPageParam_returnsFirstPageWith10Items() throws Exception {
        List<Sales> firstPageContent = Collections.nCopies(10, new Sales());
        Page<Sales> firstPage = new PageImpl<>(firstPageContent, PageRequest.of(0, 10), 25);
        when(salesService.getAllSales(any())).thenReturn(firstPage);

        mockMvc.perform(get("/api/sales"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.number").value(0));
    }

    @Test
    void getAllSales_withPageParam_returnsCorrectPage() throws Exception {
        List<Sales> secondPageContent = Collections.nCopies(10, new Sales());
        Page<Sales> secondPage = new PageImpl<>(secondPageContent, PageRequest.of(1, 10), 25);
        when(salesService.getAllSales(any())).thenReturn(secondPage);

        mockMvc.perform(get("/api/sales").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.number").value(1));
    }

    @Test
    void getAllSales_lastPage_returnsRemainingItems() throws Exception {
        List<Sales> lastPageContent = Collections.nCopies(5, new Sales());
        Page<Sales> lastPage = new PageImpl<>(lastPageContent, PageRequest.of(2, 10), 25);
        when(salesService.getAllSales(any())).thenReturn(lastPage);

        mockMvc.perform(get("/api/sales").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.number").value(2));
    }
}
