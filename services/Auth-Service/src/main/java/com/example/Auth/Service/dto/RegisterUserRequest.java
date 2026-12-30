package com.example.Auth.Service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegisterUserRequest {

    @NotBlank
    @Size(max = 100)
    String fullName;

    @NotBlank
    @Email
    @Size(max = 255)
    String email;

    @NotBlank
    @Size(min = 8, max = 100)
    String password;
}
