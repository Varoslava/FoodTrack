package com.foodtrack.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.ToString;
import lombok.Value;

@Value
public class LoginResponse {

    @JsonProperty("access_token")
    @ToString.Exclude
    String accessToken;

    @JsonProperty("token_type")
    String tokenType;

    @ToString.Exclude
    UserInfo user;
}