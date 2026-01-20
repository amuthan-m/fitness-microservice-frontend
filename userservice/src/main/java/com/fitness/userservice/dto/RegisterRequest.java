package com.fitness.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message = "Email is required!")
    @Email(message = "Email format is invalid")
    private String email;
    private String keyCloakId;
    @NotBlank(message = "Password is required")
    @Size(min = 6,message = "Password must be atleast 6 characters")
    private String password;

    private String firstName;
    private String lastName;

}
