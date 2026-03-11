package com.eshop.auth.product.controller;

import com.eshop.auth.product.dto.ProductDto;
import com.eshop.auth.product.dto.StockStatus;
import com.eshop.auth.product.exception.ProductNotFoundException;
import com.eshop.auth.product.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration-style unit tests for {@link ProductController} using {@link MockMvc}.
 *
 * <p>Exercises HTTP contract, security enforcement, response envelope structure,
 * and error handling for AC-1 through AC-5.</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    private static final String PRODUCTS_URL = "/api/products";

    private ProductDto buildFootballProduct() {
        return ProductDto.builder()
                .id(1L).sku("SPT-001")
                .name("Nike Strike Pro Football")
                .category("Football")
                .price(new BigDecimal("29.99"))
                .stockStatus(StockStatus.IN_STOCK)
                .build();
    }

    // --- AC-1: GET /api/products with valid JWT returns 200 with all products ---

    @Test
    @WithMockUser
    @DisplayName("AC-1: GET /api/products with valid JWT returns 200 with all products")
    void should_return200WithAllProducts_when_jwtIsValid() throws Exception {
        // given
        List<ProductDto> products = List.of(buildFootballProduct());
        when(productService.getProducts(any())).thenReturn(products);

        // when / then
        mockMvc.perform(get(PRODUCTS_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].sku").value("SPT-001"))
                .andExpect(jsonPath("$.data[0].name").value("Nike Strike Pro Football"))
                .andExpect(jsonPath("$.message").value("OK"));
    }

    // --- AC-2: GET /api/products?category=Football returns filtered products ---

    @Test
    @WithMockUser
    @DisplayName("AC-2: GET /api/products?category=Football returns only Football products")
    void should_returnFilteredProducts_when_categoryParamIsProvided() throws Exception {
        // given
        List<ProductDto> footballProducts = List.of(buildFootballProduct());
        when(productService.getProducts(eq("Football"))).thenReturn(footballProducts);

        // when / then
        mockMvc.perform(get(PRODUCTS_URL).param("category", "Football"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].category").value("Football"));
    }

    // --- AC-3: GET /api/products/{id} returns correct product ---

    @Test
    @WithMockUser
    @DisplayName("AC-3: GET /api/products/{id} returns the correct single product")
    void should_returnSingleProduct_when_validIdProvided() throws Exception {
        // given
        ProductDto product = buildFootballProduct();
        when(productService.getProductById(1L)).thenReturn(product);

        // when / then
        mockMvc.perform(get(PRODUCTS_URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.sku").value("SPT-001"))
                .andExpect(jsonPath("$.data.name").value("Nike Strike Pro Football"));
    }

    // --- AC-4: GET /api/products without JWT returns 401 ---

    @Test
    @DisplayName("AC-4: GET /api/products without JWT returns 401 Unauthorized")
    void should_return401_when_noJwtProvided() throws Exception {
        // when / then — no @WithMockUser, so request is unauthenticated
        mockMvc.perform(get(PRODUCTS_URL))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("AC-4: GET /api/products/{id} without JWT returns 401 Unauthorized")
    void should_return401_when_noJwtProvidedForProductById() throws Exception {
        // when / then — no @WithMockUser, so request is unauthenticated
        mockMvc.perform(get(PRODUCTS_URL + "/1"))
                .andExpect(status().isUnauthorized());
    }

    // --- AC-5: GET /api/products/{invalidId} returns 404 ---

    @Test
    @WithMockUser
    @DisplayName("AC-5: GET /api/products/{invalidId} returns 404 with success:false")
    void should_return404_when_productIdNotFound() throws Exception {
        // given
        when(productService.getProductById(999L)).thenThrow(new ProductNotFoundException(999L));

        // when / then
        mockMvc.perform(get(PRODUCTS_URL + "/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Product not found"));
    }
}
