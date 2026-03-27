package com.septeo.ulyses.technical.test.config;

import com.septeo.ulyses.technical.test.entity.Brand;
import com.septeo.ulyses.technical.test.service.BrandService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = com.septeo.ulyses.technical.test.controller.BrandController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("TEST")
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BrandService brandService;

    @BeforeEach
    void setUp() {
        Brand testBrand = new Brand();
        testBrand.setId(1L);
        testBrand.setName("Test Brand");
        
        when(brandService.getAllBrands()).thenReturn(java.util.List.of(testBrand));
        when(brandService.getBrandById(1L)).thenReturn(Optional.of(testBrand));
        when(brandService.saveBrand(any(Brand.class))).thenReturn(testBrand);
    }

    @Test
    void getBrands_withoutAuth_returnsOk() throws Exception {
        mockMvc.perform(get("/api/brands"))
                .andExpect(status().isOk());
    }

    @Test
    void getBrandById_withoutAuth_returnsOk() throws Exception {
        mockMvc.perform(get("/api/brands/1"))
                .andExpect(status().isOk());
    }

    @Test
    void createBrand_withoutAuth_returnsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/brands")
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .contentType("application/json")
                        .content("{\"name\":\"Test\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createBrand_withAuth_returnsCreated() throws Exception {
        mockMvc.perform(post("/api/brands")
                        .with(SecurityMockMvcRequestPostProcessors.user("user").authorities(new SimpleGrantedAuthority("POST_AUTHORITY")))
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .contentType("application/json")
                        .content("{\"name\":\"Test\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void updateBrand_withoutAuth_returnsUnauthorized() throws Exception {
        mockMvc.perform(put("/api/brands/1")
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .contentType("application/json")
                        .content("{\"name\":\"Test\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void updateBrand_withAuth_returnsOk() throws Exception {
        mockMvc.perform(put("/api/brands/1")
                        .with(SecurityMockMvcRequestPostProcessors.user("user").authorities(new SimpleGrantedAuthority("PUT_AUTHORITY")))
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .contentType("application/json")
                        .content("{\"name\":\"Test\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void deleteBrand_withoutAuth_returnsUnauthorized() throws Exception {
        mockMvc.perform(delete("/api/brands/1")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deleteBrand_withAuth_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/brands/1")
                        .with(SecurityMockMvcRequestPostProcessors.user("user").authorities(new SimpleGrantedAuthority("DELETE_AUTHORITY")))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isNoContent());
    }
}
