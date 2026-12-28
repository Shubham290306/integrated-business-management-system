package com.ibms.backend.dto;

import com.ibms.backend.model.enums.ClientStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClientRequest(
        @NotBlank(message = "Company name is required")
        @Size(max = 150, message = "Company name must be at most 150 characters")
        String companyName,

        @Size(max = 100, message = "Business type must be at most 100 characters")
        String businessType,

        @Size(max = 255, message = "Address must be at most 255 characters")
        String address,

        @NotBlank(message = "Contact person is required")
        @Size(max = 100, message = "Contact person must be at most 100 characters")
        String contactPerson,

        @Pattern(regexp = "^$|^[0-9]{10}$", message = "Contact phone must be exactly 10 digits")
        String contactPhone,

        @Email(message = "Enter a valid contact email")
        @Size(max = 120, message = "Contact email must be at most 120 characters")
        String contactEmail,

        String businessRequirements,

        ClientStatus status
) {
}
