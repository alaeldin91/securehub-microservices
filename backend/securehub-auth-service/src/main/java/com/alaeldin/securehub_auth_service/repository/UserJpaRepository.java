package com.alaeldin.securehub_auth_service.repository;

import com.alaeldin.securehub_auth_service.domain.User;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
@Hidden
public interface UserJpaRepository extends JpaRepository<User, UUID>
{
    boolean existsByEmail(String email);

   User findByEmail(String email);

}
