package com.alaeldin.securehub_auth_service.mapper;

import com.alaeldin.securehub_auth_service.domain.User;
import com.alaeldin.securehub_auth_service.dto.request.UserRequest;
import com.alaeldin.securehub_auth_service.dto.resposne.UserResponse;
import org.mapstruct.*;

import java.util.List;


@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    /**
     * Convert User entity to UserResponse DTO
     * @param user the user entity
     * @return user response DTO
     */
    UserResponse toUserResponse(User user);



    /**
     * @param users list of user entities
     * @return list of user response DTOs
     */
    List<UserResponse> toUserResponseList(List<User> users);

    /**
     * Convert UserRequest DTO to User entity for user creation
     * @param userRequest the user request DTO
     * @return user entity (password, id, and createdDate handled separately in service)
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "password", ignore = true) // Password will be encrypted in service layer
    @Mapping(target = "role", source = "role", qualifiedByName = "mapRole")
    User toUserEntity(UserRequest userRequest);

    /**
     * Update existing user entity from DTO
     * @param dto  the update request DTO
     * @param user the existing user entity to be updated
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "password", ignore = true) // Password handled separately in service layer
    void updateUserFromDto(UserRequest dto, @MappingTarget User user);

    /**
     * Custom method to map role string to proper format
     */
    @Named("mapRole")
    default String mapRole(String roleString) {
        if (roleString == null || roleString.isBlank()) {
            return "User"; // Default role
        }

        // Convert to proper case format expected by Role enum
        switch (roleString.toUpperCase()) {
            case "ADMIN":
                return "Admin";
            case "USER":
                return "User";
            default:
                return "User"; // Default fallback
        }
    }
}

