package com.foodtrack.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

import java.util.Locale;

@Data
public class RegisterRequest {

    @NotBlank
    @Size(max = 100)
    @ToString.Exclude
    private String name;

    @NotBlank
    @Email
    @Size(max = 255)
    @ToString.Exclude
    private String email;

    @NotBlank
    @Size(min = 8, max = 72)
    @ToString.Exclude
    private String password;

    public void setEmail(String email) {
        this.email = email == null
                ? null
                : email.strip().toLowerCase(Locale.ROOT);
    }
}