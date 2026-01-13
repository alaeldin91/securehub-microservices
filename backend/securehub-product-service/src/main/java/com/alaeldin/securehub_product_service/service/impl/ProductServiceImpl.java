package com.alaeldin.securehub_product_service.service.impl;

import com.alaeldin.securehub_product_service.domain.Product;
import com.alaeldin.securehub_product_service.dto.ProductDto;
import com.alaeldin.securehub_product_service.exception.NameAlreadyExistsException;
import com.alaeldin.securehub_product_service.exception.ResourceNotFoundException;
import com.alaeldin.securehub_product_service.mapper.ProductMapper;
import com.alaeldin.securehub_product_service.repository.ProductJpaRepository;
import com.alaeldin.securehub_product_service.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@RequiredArgsConstructor
@Service
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductJpaRepository productJpaRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public String createProduct(ProductDto productDto) {
        log.info("Creating new product with name: {}", productDto.getName());

        // Check if product with the same name already exists
        if (productJpaRepository.existsByName(productDto.getName())) {
            log.error("Product with name {} already exists", productDto.getName());
            throw new NameAlreadyExistsException("name", productDto.getName());
        }

        // Convert DTO to entity and save
        Product product = productMapper.toEntity(productDto);
        Product savedProduct = productJpaRepository.save(product);

        log.info("Successfully created product with ID: {}", savedProduct.getId());
        return savedProduct.getId().toString();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDto findByProductId(UUID productId) {
        log.info("Finding product with ID: {}", productId);

        Product product = productJpaRepository.findById(productId)
                .orElseThrow(() -> {
                    log.error("Product not found with ID: {}", productId);
                    return new ResourceNotFoundException("Product", "id", productId);
                });

        log.info("Successfully found product with ID: {}", productId);
        return productMapper.toDto(product);
    }

    @Override
    @Transactional
    public ProductDto updateProduct(UUID productId, ProductDto productDto) {
        log.info("Updating product with ID: {}", productId);

        // Find existing product
        Product existingProduct = productJpaRepository.findById(productId)
                .orElseThrow(() -> {
                    log.error("Product not found with ID: {}", productId);
                    return new ResourceNotFoundException("Product", "id", productId);
                });

        // Check if the new name conflicts with another product
        if (productDto.getName() != null && !productDto.getName().equals(existingProduct.getName())) {
            if (productJpaRepository.existsByName(productDto.getName())) {
                log.error("Product with name {} already exists", productDto.getName());
                throw new NameAlreadyExistsException("name", productDto.getName());
            }
        }

        // Update fields if provided
        if (productDto.getName() != null) {
            existingProduct.setName(productDto.getName());
        }
        if (productDto.getCategory() != null) {
            existingProduct.setCategory(productDto.getCategory());
        }
        if (productDto.getStatus() != null) {
            existingProduct.setStatus(productDto.getStatus());
        }

        Product updatedProduct = productJpaRepository.save(existingProduct);

        log.info("Successfully updated product with ID: {}", productId);
        return productMapper.toDto(updatedProduct);
    }

    @Override
    @Transactional
    public void deleteProduct(UUID productId) {
        log.info("Deleting product with ID: {}", productId);

        // Check if product exists
        if (!productJpaRepository.existsById(productId)) {
            log.error("Product not found with ID: {}", productId);
            throw new ResourceNotFoundException("Product", "id", productId);
        }

        productJpaRepository.deleteById(productId);

        log.info("Successfully deleted product with ID: {}", productId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByName(String name) {
        log.debug("Checking if product exists with name: {}", name);
        return productJpaRepository.existsByName(name);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDto> getAllProduct(int size, int page) {
        log.info("Fetching all products with page: {} and size: {}", page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<Product> productPage = productJpaRepository.findAll(pageable);

        log.info("Successfully retrieved {} products", productPage.getTotalElements());
        return productPage.map(productMapper::toDto);
    }
}
