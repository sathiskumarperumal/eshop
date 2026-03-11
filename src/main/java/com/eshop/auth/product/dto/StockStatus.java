package com.eshop.auth.product.dto;

/**
 * Enumeration representing the stock availability status of a product.
 */
public enum StockStatus {

    /** Product is fully available for purchase. */
    IN_STOCK,

    /** Product has limited availability. */
    LIMITED_STOCK,

    /** Product is currently unavailable. */
    OUT_OF_STOCK
}
