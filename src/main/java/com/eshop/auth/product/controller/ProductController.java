package com.eshop.auth.product.controller;

import com.eshop.auth.dto.ApiResponse;
import com.eshop.auth.product.dto.ProductDto;
import com.eshop.auth.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing the sports goods product catalogue API.
 *
 * <p>All endpoints are secured and require a valid JWT Bearer token.
 * The {@code /api/products} path is protected by Spring Security's filter chain,
 * and additionally guarded by {@code @PreAuthorize("isAuthenticated()")} at the method level.</p>
 */
@RestController
@RequestMapping("/api/products")
@Slf4j
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * Returns all products in the catalogue, with an optional category filter.
     *
     * <p>Satisfies:
     * <ul>
     *   <li>AC-1: GET /api/products with valid JWT returns 200 with all 10 products</li>
     *   <li>AC-2: GET /api/products?category=Football returns only Football products</li>
     *   <li>AC-4: Requests without a valid JWT return 401 (enforced by the security filter chain)</li>
     * </ul>
     * </p>
     *
     * @param category optional category name to filter products; if {@code null} or blank, all products are returned
     * @return 200 OK with a list of {@link ProductDto} instances wrapped in {@link ApiResponse}
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ProductDto>>> getProducts(
            @RequestParam(required = false) String category) {
        log.info("GET /api/products — category={}", category);
        List<ProductDto> products = productService.getProducts(category);
        return ResponseEntity.ok(ApiResponse.<List<ProductDto>>builder()
                .success(true)
                .data(products)
                .message("OK")
                .build());
    }

    /**
     * Returns a single product by its unique ID.
     *
     * <p>Satisfies:
     * <ul>
     *   <li>AC-3: GET /api/products/{id} returns the correct single product</li>
     *   <li>AC-5: GET /api/products/{invalidId} returns 404 with success:false and message 'Product not found'</li>
     * </ul>
     * The 404 response envelope is produced by the global exception handler when
     * {@link com.eshop.auth.product.exception.ProductNotFoundException} is thrown.</p>
     *
     * @param id the unique product ID
     * @return 200 OK with the matching {@link ProductDto} wrapped in {@link ApiResponse}
     */
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ProductDto>> getProductById(@PathVariable Long id) {
        log.info("GET /api/products/{}", id);
        ProductDto product = productService.getProductById(id);
        return ResponseEntity.ok(ApiResponse.<ProductDto>builder()
                .success(true)
                .data(product)
                .message("OK")
                .build());
    }
}
