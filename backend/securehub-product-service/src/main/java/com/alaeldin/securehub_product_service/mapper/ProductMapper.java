package com.alaeldin.securehub_product_service.mapper;

import com.alaeldin.securehub_product_service.domain.Product;
import com.alaeldin.securehub_product_service.dto.ProductDto;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for converting between Product entity and ProductDto.
 * This mapper provides bi-directional conversion with automatic field mapping.
 */
@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface ProductMapper {

    /**
     * Converts a Product entity to a ProductDto.
     *
     * @param product the Product entity to convert
     * @return the converted ProductDto
     */
    ProductDto toDto(Product product);

    /**
     * Converts a ProductDto to a Product entity.
     *
     * @param productDto the ProductDto to convert
     * @return the converted Product entity
     */
    Product toEntity(ProductDto productDto);

    /**
     * Converts a list of Product entities to a list of ProductDtos.
     *
     * @param products the list of Product entities to convert
     * @return the list of converted ProductDtos
     */
    List<ProductDto> toDtoList(List<Product> products);

    /**
     * Converts a list of ProductDtos to a list of Product entities.
     *
     * @param productDtos the list of ProductDtos to convert
     * @return the list of converted Product entities
     */
    List<Product> toEntityList(List<ProductDto> productDtos);

    /**
     * @param productDto the ProductDto containing update data
     * @param product the existing Product entity to update
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDto(ProductDto productDto, @MappingTarget Product product);

}

