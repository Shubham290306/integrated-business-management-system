package com.ibms.backend.dto;

import com.ibms.backend.model.enums.LeadStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record LeadRequest(
        @NotBlank(message = "Lead name is required")
        @Size(max = 150, message = "Lead name must be at most 150 characters")
        String leadName,

        @Size(max = 100, message = "Contact person must be at most 100 characters")
        String contactPerson,

        @Pattern(regexp = "^$|^[0-9]{10}$", message = "Phone number must be exactly 10 digits")
        String phone,

        @Email(message = "Enter a valid email address")
        @Size(max = 120, message = "Email must be at most 120 characters")
        String email,

        @NotBlank(message = "Lead source is required")
        @Size(max = 50, message = "Lead source must be at most 50 characters")
        String leadSource,

        @NotBlank(message = "Product or service required is mandatory")
        @Size(max = 150, message = "Product/service must be at most 150 characters")
        String productService,

        LeadStatus status,

        Long assignedUserId,

        LocalDate followupDate,

        @Size(max = 500, message = "Remarks must be at most 500 characters")
        String remarks
) {
}
