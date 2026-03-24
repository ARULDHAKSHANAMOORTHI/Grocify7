package com.smartgrocery.dto.request;

import com.smartgrocery.enums.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "User registration request")
public class RegisterRequest {
    @NotBlank
    @Schema(description = "User's full name", example = "John Doe")
    private String name;

    @NotBlank
    @Email
    @Schema(description = "User's email address", example = "john@example.com")
    private String email;

    @NotBlank
    @Size(min = 8, message = "Password must be at least 8 characters")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!*_\\-]).{8,}$",
        message = "Password must contain at least one uppercase letter, one lowercase letter, one digit, and one special character (@#$%^&+=!*_-)"
    )
    @Schema(description = "Password: min 8 chars, uppercase, lowercase, digit, special char", example = "Admin@123")
    private String password;

    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be exactly 10 digits (numbers only)")
    @Schema(description = "User's phone number - exactly 10 digits", example = "9876543210")
    private String phone;

    @NotNull
    @Schema(description = "User's role in the system", example = "CUSTOMER")
    private Role role;
}
