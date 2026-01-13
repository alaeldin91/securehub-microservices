package com.alaeldin.securehub_product_service.seeder;

import com.alaeldin.securehub_product_service.constant.Status;
import com.alaeldin.securehub_product_service.domain.Product;
import com.alaeldin.securehub_product_service.repository.ProductJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * Database seeder configuration for initializing default product data.
 * Creates sample products if they don't exist.
 */
@Configuration
@Slf4j
@RequiredArgsConstructor
public class DatabaseSeeder {

    @Value("${app.seeder.enabled:true}")
    private boolean seederEnabled;

    /**
     * Seeds the database with default products if they don't exist.
     *
     * @param productRepository the product repository
     * @return CommandLineRunner that executes the seeding logic
     */
    @Bean
    public CommandLineRunner seedDatabase(ProductJpaRepository productRepository) {
        return args -> {
            if (!seederEnabled) {
                log.info("Database seeding is disabled");
                return;
            }

            log.info("=".repeat(60));
            log.info("Starting product database seeding...");
            log.info("=".repeat(60));

            try {
                int seededCount = seedProducts(productRepository);
                log.info("=".repeat(60));
                log.info("✓ Product database seeding completed successfully");
                log.info("  Total products seeded: {}", seededCount);
                log.info("=".repeat(60));
            } catch (Exception e) {
                log.error("=".repeat(60));
                log.error("✗ Error occurred during product database seeding", e);
                log.error("=".repeat(60));
                throw e;
            }
        };
    }

    /**
     * Seeds multiple products.
     *
     * @param productRepository the product repository
     * @return number of products seeded
     */
    private int seedProducts(ProductJpaRepository productRepository) {
        List<ProductSeedData> productsToSeed = getDefaultProducts();
        int seededCount = 0;

        log.info("Checking {} products for seeding...", productsToSeed.size());
        log.info("-".repeat(60));

        for (ProductSeedData productData : productsToSeed) {
            if (seedProduct(productRepository, productData)) {
                seededCount++;
            }
        }

        return seededCount;
    }

    /**
     * Seeds a single product if it doesn't exist.
     *
     * @param productRepository the product repository
     * @param productData       the product data to seed
     * @return true if product was created, false if already exists
     */
    private boolean seedProduct(ProductJpaRepository productRepository, ProductSeedData productData) {
        if (productRepository.existsByName(productData.name())) {
            log.info("⊗ Product already exists: {}", productData.name());
            return false;
        }

        log.info("⊕ Creating product: {}", productData.name());

        Product newProduct = Product.builder()
                .name(productData.name())
                .category(productData.category())
                .status(productData.status())
                .build();

        productRepository.save(newProduct);

        log.info("  Product created successfully");
        log.info("    - Name: {}", newProduct.getName());
        log.info("    - Category: {}", newProduct.getCategory());
        log.info("    - Status: {}", newProduct.getStatus());
        log.info("-".repeat(60));

        return true;
    }

    /**
     * Defines the default products to seed.
     *
     * @return list of product seed data
     */
    private List<ProductSeedData> getDefaultProducts() {
        List<ProductSeedData> products = new ArrayList<>();

        // Electronics
        products.add(new ProductSeedData("Laptop Dell XPS 15", "Electronics", Status.AVAILABLE));
        products.add(new ProductSeedData("Wireless Mouse Logitech", "Electronics", Status.AVAILABLE));
        products.add(new ProductSeedData("Mechanical Keyboard", "Electronics", Status.AVAILABLE));
        products.add(new ProductSeedData("Monitor 27 inch 4K", "Electronics", Status.AVAILABLE));
        products.add(new ProductSeedData("Webcam HD", "Electronics", Status.AVAILABLE));
        products.add(new ProductSeedData("Headphones Noise Cancelling", "Electronics", Status.AVAILABLE));

        // Accessories
        products.add(new ProductSeedData("USB-C Hub", "Accessories", Status.AVAILABLE));
        products.add(new ProductSeedData("Laptop Stand", "Accessories", Status.AVAILABLE));

        // Storage
        products.add(new ProductSeedData("External SSD 1TB", "Storage", Status.AVAILABLE));

        // Furniture
        products.add(new ProductSeedData("Office Chair Ergonomic", "Furniture", Status.UNAVAILABLE));

        return products;
    }

    /**
     * Record to hold product seed data.
     */
    private record ProductSeedData(String name, String category, Status status) {
    }
}

