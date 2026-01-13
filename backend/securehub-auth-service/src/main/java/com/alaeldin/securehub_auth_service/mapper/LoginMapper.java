package com.alaeldin.securehub_auth_service.mapper;

import com.alaeldin.securehub_auth_service.domain.User;
import com.alaeldin.securehub_auth_service.dto.resposne.LoginResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper for authentication-related conversions.
 * Handles mapping User entity with JWT token to LoginResponse.
 */
@Mapper(componentModel = "spring")
public interface LoginMapper {

    /**
     * Convert User entity and JWT token to LoginResponse DTO.
     *
     * @param user  the authenticated user entity
     * @param token the generated JWT token
     * @return login response with user details and token
     */
    @Mapping(source = "user.id", target = "id")
    @Mapping(source = "user.name", target = "name")
    @Mapping(source = "user.email", target = "email")
    @Mapping(source = "user.role", target = "role")
    @Mapping(source = "user.status", target = "status")
    @Mapping(source = "user.createdDate", target = "createdDate")
    @Mapping(source = "token", target = "token")
    LoginResponse toLoginResponse(User user, String token);
}

