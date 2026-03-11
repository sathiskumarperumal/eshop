package com.eshop.auth.product.service;

import com.eshop.auth.product.dto.ProductDto;
import com.eshop.auth.product.dto.StockStatus;
import com.eshop.auth.product.exception.ProductNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ProductService}.
 *
 * <p>Covers AC-1 (all products), AC-2 (category filter), AC-3 (by ID),
 * AC-5 (not found), and edge cases for null inputs.</p>
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductCatalogueInitializer catalogueInitializer;

    @InjectMocks
    private ProductService underTest;

    private List<ProductDto> mockCatalogue;

    @BeforeEach
    void setUp() {
        mockCatalogue = List.of(
                ProductDto.builder().id(1L).sku("SPT-001").name("Nike Strike Pro Football")
                        .category("Football").price(new BigDecimal("29.99")).stockStatus(StockStatus.IN_STOCK).build(),
                ProductDto.builder().id(2L).sku("SPT-002").name("Spalding NBA Official Basketball")
                        .category("Basketball").price(new BigDecimal("49.99")).stockStatus(StockStatus.IN_STOCK).build(),
                ProductDto.builder().id(7L).sku("SPT-007").name("Adidas Ultraboost 22 Running Shoes")
                        .category("Running").price(new BigDecimal("179.99")).stockStatus(StockStatus.LIMITED_STOCK).build()
        );
        lenient().when(catalogueInitializer.getCatalogue()).thenReturn(mockCatalogue);
    }

    // --- getProducts(null) — AC-1 ---

    @Test
    @DisplayName("AC-1: GET /api/products with valid JWT returns all products when no category filter")
    void should_returnAllProducts_when_categoryIsNull() {
        // when
        List<ProductDto> result = underTest.getProducts(null);

        // then
        assertThat(result).hasSize(3);
        assertThat(result).extracting(ProductDto::getSku)
                .containsExactly("SPT-001", "SPT-002", "SPT-007");
    }

    @Test
    @DisplayName("AC-1: GET /api/products returns all products when category is blank string")
    void should_returnAllProducts_when_categoryIsBlank() {
        // when
        List<ProductDto> result = underTest.getProducts("  ");

        // then
        assertThat(result).hasSize(3);
    }

    // --- getProducts(category) — AC-2 ---

    @Test
    @DisplayName("AC-2: GET /api/products?category=Football returns only Football products")
    void should_returnFilteredProducts_when_categoryIsFootball() {
        // when
        List<ProductDto> result = underTest.getProducts("Football");

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getSku()).isEqualTo("SPT-001");
        assertThat(result.get(0).getCategory()).isEqualTo("Football");
    }

    @Test
    @DisplayName("AC-2: category filter is case-insensitive")
    void should_returnFilteredProducts_when_categoryIsCaseInsensitive() {
        // when
        List<ProductDto> result = underTest.getProducts("football");

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getSku()).isEqualTo("SPT-001");
    }

    @Test
    @DisplayName("AC-2: category filter returns empty list when no products match")
    void should_returnEmptyList_when_categoryHasNoMatches() {
        // when
        List<ProductDto> result = underTest.getProducts("Boxing");

        // then
        assertThat(result).isEmpty();
    }

    // --- getProductById(id) — AC-3 ---

    @Test
    @DisplayName("AC-3: GET /api/products/{id} returns the correct single product")
    void should_returnProduct_when_validIdProvided() {
        // when
        ProductDto result = underTest.getProductById(2L);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(2L);
        assertThat(result.getSku()).isEqualTo("SPT-002");
        assertThat(result.getName()).isEqualTo("Spalding NBA Official Basketball");
    }

    // --- getProductById(invalidId) — AC-5 ---

    @Test
    @DisplayName("AC-5: GET /api/products/{invalidId} throws ProductNotFoundException")
    void should_throwProductNotFoundException_when_idDoesNotExist() {
        // when / then
        assertThatThrownBy(() -> underTest.getProductById(999L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("Product not found");
    }

    // --- Edge cases ---

    @Test
    @DisplayName("throws IllegalArgumentException when product ID is null")
    void should_throwIllegalArgumentException_when_idIsNull() {
        // when / then
        assertThatThrownBy(() -> underTest.getProductById(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
