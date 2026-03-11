package com.eshop.auth.product.service;

import com.eshop.auth.product.dto.ProductDto;
import com.eshop.auth.product.dto.StockStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ProductCatalogueInitializer}.
 *
 * <p>Verifies that the catalogue is correctly initialized with exactly 10 products
 * containing the expected data as per the ticket specification.</p>
 */
class ProductCatalogueInitializerTest {

    private ProductCatalogueInitializer underTest;

    @BeforeEach
    void setUp() {
        underTest = new ProductCatalogueInitializer();
        underTest.init();
    }

    @Test
    @DisplayName("AC-1: Catalogue contains exactly 10 products after initialization")
    void should_containTenProducts_when_catalogueInitialized() {
        // when
        List<ProductDto> catalogue = underTest.getCatalogue();

        // then
        assertThat(catalogue).hasSize(10);
    }

    @Test
    @DisplayName("Catalogue contains product with SKU SPT-001 and correct attributes")
    void should_containFirstProduct_when_catalogueInitialized() {
        // when
        List<ProductDto> catalogue = underTest.getCatalogue();

        // then
        ProductDto first = catalogue.get(0);
        assertThat(first.getId()).isEqualTo(1L);
        assertThat(first.getSku()).isEqualTo("SPT-001");
        assertThat(first.getCategory()).isEqualTo("Football");
        assertThat(first.getStockStatus()).isEqualTo(StockStatus.IN_STOCK);
    }

    @Test
    @DisplayName("Catalogue contains SPT-007 with LIMITED_STOCK status")
    void should_containLimitedStockProduct_when_catalogueInitialized() {
        // when
        List<ProductDto> catalogue = underTest.getCatalogue();

        // then
        ProductDto product = catalogue.stream()
                .filter(p -> "SPT-007".equals(p.getSku()))
                .findFirst()
                .orElseThrow();
        assertThat(product.getStockStatus()).isEqualTo(StockStatus.LIMITED_STOCK);
    }

    @Test
    @DisplayName("Catalogue is unmodifiable after initialization")
    void should_returnUnmodifiableList_when_catalogueAccessed() {
        // when
        List<ProductDto> catalogue = underTest.getCatalogue();

        // then
        assertThat(catalogue).isNotNull();
        org.junit.jupiter.api.Assertions.assertThrows(
                UnsupportedOperationException.class,
                () -> catalogue.add(ProductDto.builder().id(99L).build())
        );
    }
}
