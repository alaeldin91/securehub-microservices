package com.alaeldin.securehub_product_service.repository;

import com.alaeldin.securehub_product_service.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProductJpaRepository extends JpaRepository<Product, UUID> {
    boolean existsByName(String name);

}
