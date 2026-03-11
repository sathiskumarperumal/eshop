package com.eshop.auth.product.exception;

/**
 * Thrown when a requested product cannot be found in the catalogue.
 *
 * <p>Maps to HTTP 404 Not Found in the global exception handler.</p>
 */
public class ProductNotFoundException extends RuntimeException {

    /**
     * Constructs a {@link ProductNotFoundException} for the given product ID.
     *
     * @param id the product ID that was not found
     */
    public ProductNotFoundException(Long id) {
        super("Product not found: " + id);
    }
}
