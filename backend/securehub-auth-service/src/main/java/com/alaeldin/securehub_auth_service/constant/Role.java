package com.alaeldin.securehub_auth_service.constant;

import com.fasterxml.jackson.annotation.JsonValue;

public enum Role
{
    ADMIN("Admin"),
    USER("User");

    private final String dbValue;

    Role(String dbValue)
    {
        this.dbValue = dbValue;
    }

    @JsonValue
    public String getdbValue()
    {
        return dbValue;
    }

    public static Role fromDbValue(String dbValue)
    {
        if (dbValue == null) {
            throw new IllegalArgumentException("Role dbValue cannot be null");
        }

        for (Role role : Role.values())
        {
            if (role.getdbValue().equals(dbValue)) {
                return role;
            }
            if (role.name().equalsIgnoreCase(dbValue)) {
                return role;
            }
            if (role.getdbValue().equalsIgnoreCase(dbValue)) {
                return role;
            }
        }
        throw new IllegalArgumentException("No role with dbValue " + dbValue + " found. Valid values are: ADMIN, USER, Admin, User");
    }
}
