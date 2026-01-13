package com.alaeldin.securehub_auth_service.dto.resposne;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailValidationResponse {

    @JsonProperty("success")
    private boolean success;

    @JsonProperty("count")
    private int count;

    @JsonProperty("data")
    private List<UserEmailInfo> data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserEmailInfo {
        @JsonProperty("name")
        private String name;

        @JsonProperty("email")
        private String email;

        @JsonProperty("emailType")
        private String emailType;
    }
}
