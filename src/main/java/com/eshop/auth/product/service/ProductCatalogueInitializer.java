package com.eshop.auth.product.service;

import com.eshop.auth.product.dto.ProductDto;
import com.eshop.auth.product.dto.StockStatus;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Initializes the static, in-memory sports goods catalogue on application startup.
 *
 * <p>The catalogue contains exactly 10 products and is built once via {@link PostConstruct}.
 * The list is exposed as an unmodifiable view to prevent external mutation.</p>
 */
@Component
@Slf4j
public class ProductCatalogueInitializer {

    @Getter
    private List<ProductDto> catalogue;

    /**
     * Builds the static catalogue of 10 sports goods products.
     *
     * <p>Called automatically by Spring after dependency injection is complete.
     * The resulting list is wrapped in an unmodifiable view.</p>
     */
    @PostConstruct
    public void init() {
        log.info("Initializing static sports goods catalogue");
        List<ProductDto> products = new ArrayList<>();

        products.add(ProductDto.builder()
                .id(1L).sku("SPT-001")
                .name("Nike Strike Pro Football")
                .category("Football")
                .price(new BigDecimal("29.99"))
                .stockStatus(StockStatus.IN_STOCK)
                .imageUrl(null)
                .build());

        products.add(ProductDto.builder()
                .id(2L).sku("SPT-002")
                .name("Spalding NBA Official Basketball")
                .category("Basketball")
                .price(new BigDecimal("49.99"))
                .stockStatus(StockStatus.IN_STOCK)
                .imageUrl(null)
                .build());

        products.add(ProductDto.builder()
                .id(3L).sku("SPT-003")
                .name("SG Sunny Tony Cricket Bat (English Willow)")
                .category("Cricket")
                .price(new BigDecimal("74.99"))
                .stockStatus(StockStatus.IN_STOCK)
                .imageUrl(null)
                .build());

        products.add(ProductDto.builder()
                .id(4L).sku("SPT-004")
                .name("Wilson Clash 100 Tennis Racket")
                .category("Tennis")
                .price(new BigDecimal("149.99"))
                .stockStatus(StockStatus.IN_STOCK)
                .imageUrl(null)
                .build());

        products.add(ProductDto.builder()
                .id(5L).sku("SPT-005")
                .name("Yonex Astrox 99 Badminton Racket")
                .category("Badminton")
                .price(new BigDecimal("89.99"))
                .stockStatus(StockStatus.IN_STOCK)
                .imageUrl(null)
                .build());

        products.add(ProductDto.builder()
                .id(6L).sku("SPT-006")
                .name("Speedo Biofuse Flexiseal Swimming Goggles")
                .category("Swimming")
                .price(new BigDecimal("24.99"))
                .stockStatus(StockStatus.IN_STOCK)
                .imageUrl(null)
                .build());

        products.add(ProductDto.builder()
                .id(7L).sku("SPT-007")
                .name("Adidas Ultraboost 22 Running Shoes")
                .category("Running")
                .price(new BigDecimal("179.99"))
                .stockStatus(StockStatus.LIMITED_STOCK)
                .imageUrl(null)
                .build());

        products.add(ProductDto.builder()
                .id(8L).sku("SPT-008")
                .name("Manduka PRO Yoga Mat 6mm")
                .category("Yoga & Fitness")
                .price(new BigDecimal("99.99"))
                .stockStatus(StockStatus.IN_STOCK)
                .imageUrl(null)
                .build());

        products.add(ProductDto.builder()
                .id(9L).sku("SPT-009")
                .name("Giro Synthe MIPS Road Cycling Helmet")
                .category("Cycling")
                .price(new BigDecimal("129.99"))
                .stockStatus(StockStatus.IN_STOCK)
                .imageUrl(null)
                .build());

        products.add(ProductDto.builder()
                .id(10L).sku("SPT-010")
                .name("Everlast Pro Style Training Boxing Gloves")
                .category("Boxing")
                .price(new BigDecimal("44.99"))
                .stockStatus(StockStatus.IN_STOCK)
                .imageUrl(null)
                .build());

        this.catalogue = Collections.unmodifiableList(products);
        log.info("Catalogue initialized with {} products", this.catalogue.size());
    }
}
