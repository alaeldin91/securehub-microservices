package com.alaeldin.securehub_product_service.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when a requested resource is not found.
 * Returns HTTP 404 NOT FOUND status.
 *
 * <p>Supports multiple ID types: UUID, String, Long, Integer.</p>
 *
 * @author SecureHub Team
 * @version 2.0
 * @since 1.0
 */
@Getter
@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Name of the resource that was not found (e.g., "User", "Order").
     */
    private final String resourceName;

    /**
     * Name of the field
     */
    private final String fieldName;

    /**
     * Value of the field
     */
    private final Object fieldValue;

    /**
     * Constructor for resource not found with any ID type.
     *
     * @param resourceName the resource type
     * @param fieldName the field name
     * @param fieldValue the field value
     */
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s not found with %s: '%s'", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

}
