package com.alaeldin.securehub_product_service.service;

import com.alaeldin.securehub_product_service.dto.ProductDto;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface ProductService {

  /**
     * Create a new product.
     *
     * @param productDto the product creation request containing necessary details
     * @return the UUID of the newly created product
     */

    String createProduct(ProductDto productDto);

    /**
     * Find a product by their unique identifier.
     *
     * @param productId the UUID of the product
     * @return the product response DTO
     */
    ProductDto findByProductId(UUID productId);

    /**
     * Update an existing product.
     *
     * @param userId the UUID of the product to update
     * @param productDto the update request containing new values
     * @return the updated product response DTO
     */
    ProductDto updateProduct(UUID userId, ProductDto productDto);

   /**
     * Delete a product by their unique identifier.
     *
     * @param productId the UUID of the product to delete
     */
    void deleteProduct(UUID productId);

    /**
     * Check if a product exists by name.
     *
     * @param name the name to check
     * @return true if a product with the name exists, false otherwise
     */

    boolean existsByName(String name);

    /**
     * Get all products with pagination.
     *
     * @param size the pagination information
     * @return a page of product response DTOs
     */
    Page<ProductDto> getAllProduct(int size, int page);

}
