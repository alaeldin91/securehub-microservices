package com.alaeldin.securehub_auth_service.seeder;

import com.alaeldin.securehub_auth_service.constant.Role;
import com.alaeldin.securehub_auth_service.constant.Status;
import com.alaeldin.securehub_auth_service.domain.User;
import com.alaeldin.securehub_auth_service.dto.request.UserRequest;
import com.alaeldin.securehub_auth_service.repository.UserJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;

/**
 * Database seeder configuration for initializing default data.
 * Creates multiple users with different roles if they don't exist.
 */
@Configuration
@Slf4j
@RequiredArgsConstructor
public class DataBaseSeeder {

    private final PasswordEncoder passwordEncoder;


    @Value("${app.seeder.enabled:true}")
    private boolean seederEnabled;

    /**
     * Seeds the database with default users if they don't exist.
     *
     * @param userRepository the user repository
     * @return CommandLineRunner that executes the seeding logic
     */
    @Bean
    public CommandLineRunner seedDatabase(UserJpaRepository userRepository) {
        return args -> {
            if (!seederEnabled) {
                log.info("Database seeding is disabled");
                return;
            }

            log.info("=".repeat(60));
            log.info("Starting database seeding...");
            log.info("=".repeat(60));

            try {
                int seededCount = seedUsers(userRepository);
                log.info("=".repeat(60));
                log.info("✓ Database seeding completed successfully");
                log.info("  Total users seeded: {}", seededCount);
                log.info("=".repeat(60));
            } catch (Exception e) {
                log.error("=".repeat(60));
                log.error("✗ Error occurred during database seeding", e);
                log.error("=".repeat(60));
                throw e;
            }
        };
    }

    /**
     * Seeds multiple users with different roles.
     *
     * @param userRepository the user repository
     * @return number of users seeded
     */
    private int seedUsers(UserJpaRepository userRepository) {
        List<UserRequest> usersToSeed = getDefaultUsers();
        int seededCount = 0;

        log.info("Checking {} users for seeding...", usersToSeed.size());
        log.info("-".repeat(60));

        for (UserRequest userRequest : usersToSeed) {
            if (seedUser(userRepository, userRequest)) {
                seededCount++;
            }
        }

        return seededCount;
    }

    /**
     * Seeds a single user if they don't exist.
     *
     * @param userRepository the user repository
     * @param userRequest    the user request data to seed
     * @return true if user was created, false if already exists
     */
    private boolean seedUser(UserJpaRepository userRepository, UserRequest userRequest) {
        User existingUser = userRepository.findByEmail(userRequest.getEmail());

        if (existingUser != null) {
            log.info("⊗ User already exists: {} ({})", userRequest.getEmail(), userRequest.getRole());
            return false;
        }

        log.info("⊕ Creating user: {} ({})", userRequest.getEmail(), userRequest.getRole());

        User newUser = User.builder()
                .email(userRequest.getEmail())
                .name(userRequest.getName())
                .password(passwordEncoder.encode(userRequest.getPassword()))
                .role(userRequest.getRole())
                .status(userRequest.getStatus())
                .build();

        userRepository.save(newUser);

        log.info("  ✓ User created successfully");
        log.info("    - Name: {}", newUser.getName());
        log.info("    - Email: {}", newUser.getEmail());
        log.info("    - Role: {}", newUser.getRole().getdbValue());
        log.info("    - Status: {}", newUser.getStatus());

        if (userRequest.getRole().equals(Role.ADMIN.getdbValue())) {
            log.warn("    ⚠ Please change the admin password after first login!");
        }

        log.info("-".repeat(60));

        return true;
    }

    /**
     * Defines the default users to seed.
     *
     * @return list of user requests
     */
    private List<UserRequest> getDefaultUsers() {
        List<UserRequest> users = new ArrayList<>();

        // Admin user
        users.add(UserRequest.builder()
                .email("admin@securehub.com")
                .name("System Administrator")
                .password("Admin@123")
                .role(Role.ADMIN.getdbValue())
                .status(Status.ACTIVE)
                .build());

        // Regular users
        users.add(UserRequest.builder()
                .email("hussam.musa@securehub.com")
                .name("Hussam Musa")
                .password("User@123")
                .role(Role.USER.getdbValue())
                .status(Status.ACTIVE)
                .build());

        users.add(UserRequest.builder()
                .email("alaeldin.musa@securehub.com")
                .name("Alaeldin Musa")
                .password("User@123")
                .role(Role.USER.getdbValue())
                .status(Status.ACTIVE)
                .build());

        users.add(UserRequest.builder()
                .email("suliman.hassan@securehub.com")
                .name("Suliman Hassan")
                .password("User@123")
                .role(Role.USER.getdbValue())
                .status(Status.ACTIVE)
                .build());

        users.add(UserRequest.builder()
                .email("amin.musa@securehub.com")
                .name("Amin Musa")
                .password("User@123")
                .role(Role.USER.getdbValue())
                .status(Status.ACTIVE)
                .build());

        // Inactive user example
        users.add(UserRequest.builder()
                .email("inactive.user@securehub.com")
                .name("Inactive User")
                .password("User@123")
                .role(Role.USER.getdbValue())
                .status(Status.INACTIVE)
                .build());

        return users;
    }
}

