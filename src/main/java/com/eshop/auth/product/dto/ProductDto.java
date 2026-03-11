package com.eshop.auth.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Data Transfer Object representing a sports goods product in the catalogue.
 *
 * <p>Used as the response payload for all Products API endpoints.
 * Entities are never exposed directly — this DTO is the only outbound representation.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDto {

    /**
     * Unique numeric identifier for the product.
     */
    private Long id;

    /**
     * Stock-keeping unit code (e.g. SPT-001).
     */
    private String sku;

    /**
     * Full display name of the product.
     */
    private String name;

    /**
     * Sports category the product belongs to (e.g. Football, Cricket).
     */
    private String category;

    /**
     * Retail price of the product in USD.
     */
    private BigDecimal price;

    /**
     * Current stock availability status.
     */
    private StockStatus stockStatus;

    /**
     * URL of the product image. May be {@code null} if no image is available.
     */
    private String imageUrl;
}
