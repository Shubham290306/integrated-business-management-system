package com.ibms.backend.dto;

import com.ibms.backend.model.enums.EmploymentType;
import com.ibms.backend.model.enums.LoanStatus;
import com.ibms.backend.model.enums.LoanType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record LoanApplicationRequest(
        @NotBlank(message = "Customer name is required")
        @Size(max = 100, message = "Customer name must be at most 100 characters")
        String customerName,

        @NotBlank(message = "Mobile number is required")
        @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must be exactly 10 digits")
        String mobile,

        @Email(message = "Enter a valid email address")
        @Size(max = 120, message = "Email must be at most 120 characters")
        String email,

        @NotNull(message = "Loan type is required")
        LoanType loanType,

        @NotNull(message = "Employment / business type is required")
        EmploymentType employmentType,

        @DecimalMin(value = "0.0", inclusive = true, message = "Monthly income cannot be negative")
        BigDecimal monthlyIncome,

        @NotNull(message = "Loan amount requested is required")
        @DecimalMin(value = "1.0", inclusive = true, message = "Loan amount must be greater than 0")
        BigDecimal loanAmount,

        @NotBlank(message = "Purpose of loan is required")
        @Size(max = 255, message = "Purpose must be at most 255 characters")
        String purpose,

        @Size(max = 80, message = "City must be at most 80 characters")
        String city,

        LoanStatus status
) {
}
