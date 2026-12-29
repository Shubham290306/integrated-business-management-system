package com.ibms.backend.dto;

import com.ibms.backend.model.enums.CreditCardStatus;
import com.ibms.backend.model.enums.EmploymentType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CreditCardApplicationRequest(
        @NotBlank(message = "Customer name is required")
        @Size(max = 100, message = "Customer name must be at most 100 characters")
        String customerName,

        @NotBlank(message = "Mobile number is required")
        @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must be exactly 10 digits")
        String mobile,

        @Email(message = "Enter a valid email address")
        @Size(max = 120, message = "Email must be at most 120 characters")
        String email,

        @NotNull(message = "Employment type is required")
        EmploymentType employmentType,

        @DecimalMin(value = "0.0", inclusive = true, message = "Monthly income cannot be negative")
        BigDecimal monthlyIncome,

        @Size(max = 80, message = "City must be at most 80 characters")
        String city,

        @NotBlank(message = "Required card / product is mandatory")
        @Size(max = 100, message = "Required card must be at most 100 characters")
        String requiredCard,

        CreditCardStatus status
) {
}
