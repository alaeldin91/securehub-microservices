package com.alaeldin.securehub_product_service.dto;

import com.alaeldin.securehub_product_service.constant.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
@EqualsAndHashCode
@Schema(description = "Product data transfer object for API operations")
public class ProductDto {

    @Schema(description = "Product unique identifier (used for updates)", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID id;

    @NotBlank(message = "Product name cannot be blank")
    @Size(min = 2, max = 100, message = "Product name must be between 2 and 100 characters")
    @Schema(description = "Product name", example = "Laptop", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotBlank(message = "Product category cannot be blank")
    @Size(min = 2, max = 100, message = "Product category must be between 2 and 100 characters")
    @Schema(description = "Product category", example = "Electronics", requiredMode = Schema.RequiredMode.REQUIRED)
    private String category;

    @NotNull(message = "Product status cannot be null")
    @Schema(description = "Product availability status", example = "AVAILABLE", requiredMode = Schema.RequiredMode.REQUIRED)
    private Status status;



}
