package com.alaeldin.securehub_product_service.controller;

import com.alaeldin.securehub_product_service.dto.ProductDto;
import com.alaeldin.securehub_product_service.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.util.UUID;

@Tag(name = "Product Controller", description = "APIs for managing products")
@RestController
@RequestMapping("/api/v1/product")
@RequiredArgsConstructor
@Validated
@CrossOrigin(origins = {"http://localhost:4200", "http://127.0.0.1:4200"},
             allowCredentials = "true",
             methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class ProductController {

    private final ProductService productService;

    @Operation(
            summary = "Get all products",
            description = "Endpoint to retrieve a paginated list of all products. Default page is 0 and default size is 10."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list of products"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination parameters"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping
    public ResponseEntity<Page<ProductDto>> getProducts(
            @Parameter(description = "Page number (0-indexed)", example = "0")
            @RequestParam(value = "page", defaultValue = "0") @Min(0) int pageNumber,
            @Parameter(description = "Number of items per page", example = "10")
            @RequestParam(value = "size", defaultValue = "10") @Min(1) int pageSize
    ) {
        Page<ProductDto> productPage = productService.getAllProduct(pageSize, pageNumber);
        return ResponseEntity.ok(productPage);
    }

    @Operation(
            summary = "Get product by ID",
            description = "Endpoint to retrieve a product by its unique identifier (UUID format)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved product"),
            @ApiResponse(responseCode = "400", description = "Invalid UUID format"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(
            @Parameter(description = "Product ID in UUID format", example = "550e8400-e29b-41d4-a716-446655440000", required = true)
            @PathVariable("id") UUID id
    ) {
        ProductDto productDto = productService.findByProductId(id);
        return ResponseEntity.ok(productDto);
    }

    @Operation(
            summary = "Create new product",
            description = "Endpoint to create a new product in the system. Product name must be unique. **Admin access required.**"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Product successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid request body or validation failed"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required"),
            @ApiResponse(responseCode = "409", description = "Product name already exists"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('Admin')")
    @PostMapping
    public ResponseEntity<ProductDto> createProduct(
            @Parameter(description = "Product creation request with required fields", required = true)
            @Valid @RequestBody ProductDto productDto
    ) {
        // Create product and get the ID
        String productId = productService.createProduct(productDto);

        // Get the created product details
        ProductDto createdProduct = productService.findByProductId(UUID.fromString(productId));

        // Build Location header URI
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(productId)
                .toUri();

        return ResponseEntity.created(location).body(createdProduct);
    }

    @Operation(
            summary = "Update product",
            description = "Endpoint to update an existing product's information. Only provided fields will be updated. Product name must be unique if changed."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product successfully updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request body, UUID format, or validation failed"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "409", description = "Product name already exists for another product"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(
            @Parameter(description = "Product ID in UUID format", example = "550e8400-e29b-41d4-a716-446655440000", required = true)
            @PathVariable("id") UUID id,
            @Parameter(description = "Product update request with fields to update", required = true)
            @Valid @RequestBody ProductDto productDto
    ) {
        ProductDto updatedProduct = productService.updateProduct(id, productDto);
        return ResponseEntity.ok(updatedProduct);
    }

    @Operation(
            summary = "Delete product",
            description = "Endpoint to permanently delete a product from the system. Warning: This is a hard delete and cannot be undone. Consider changing the product status to UNAVAILABLE instead for audit purposes. **Admin access required.**"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Product successfully deleted - No content returned"),
            @ApiResponse(responseCode = "400", description = "Invalid UUID format"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('Admin')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @Parameter(description = "Product ID in UUID format", example = "550e8400-e29b-41d4-a716-446655440000", required = true)
            @PathVariable("id") UUID id
    ) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }


}

