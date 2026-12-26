package com.ibms.backend.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public record CandidateRequest(
        @NotBlank(message = "Full name is required")
        @Pattern(regexp = "^[A-Za-z].*", message = "Name cannot start with a number or special character")
        @Size(max = 100, message = "Full name must be at most 100 characters")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        @Size(max = 120, message = "Email must be at most 120 characters")
        String email,

        @Pattern(regexp = "^$|^[0-9]{10}$", message = "Phone number must be exactly 10 digits")
        String phone,

        @Size(max = 150, message = "Qualification must be at most 150 characters")
        String qualification,

        @NotNull(message = "Experience years is required")
        @DecimalMin(value = "0.0", message = "Experience cannot be negative")
        @DecimalMax(value = "60.0", message = "Experience cannot exceed 60 years")
        BigDecimal experienceYears,

        List<String> skills
) {
}
