package com.alaeldin.securehub_auth_service.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
@Getter
@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class EmailAlreadyExistsException extends RuntimeException
{
    private final String fieldName;
    private  final  String fieldValue;
    public EmailAlreadyExistsException(String fieldName, String fieldValue)
    {
        super(String.format("Email already exists with %s : '%s'", fieldName, fieldValue));
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }
}
