package com.eshop.auth.product.service;

import com.eshop.auth.product.dto.ProductDto;
import com.eshop.auth.product.exception.ProductNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Service providing business logic for the static sports goods product catalogue.
 *
 * <p>Operates entirely in-memory; no database or JPA is involved.
 * All data is sourced from {@link ProductCatalogueInitializer}.</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ProductService {

    private final ProductCatalogueInitializer catalogueInitializer;

    /**
     * Returns all products, optionally filtered by category.
     *
     * <p>If {@code category} is {@code null} or blank, the full catalogue of 10 products
     * is returned. Category matching is case-insensitive.</p>
     *
     * @param category optional category filter; {@code null} or blank returns all products
     * @return an unmodifiable list of matching {@link ProductDto} instances
     */
    public List<ProductDto> getProducts(String category) {
        List<ProductDto> all = catalogueInitializer.getCatalogue();

        if (!StringUtils.hasText(category)) {
            log.info("Returning all {} products", all.size());
            return all;
        }

        List<ProductDto> filtered = all.stream()
                .filter(p -> p.getCategory().equalsIgnoreCase(category))
                .toList();

        log.info("Returning {} products for category='{}'", filtered.size(), category);
        return filtered;
    }

    /**
     * Returns a single product by its unique ID.
     *
     * @param id the product ID to look up
     * @return the matching {@link ProductDto}
     * @throws ProductNotFoundException if no product with the given ID exists
     * @throws IllegalArgumentException if {@code id} is {@code null}
     */
    public ProductDto getProductById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Product ID must not be null");
        }

        log.info("Looking up product: id={}", id);
        return catalogueInitializer.getCatalogue().stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> {
                    log.warn("Product not found: id={}", id);
                    return new ProductNotFoundException(id);
                });
    }
}
