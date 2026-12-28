package com.ibms.backend.dto;

import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record FollowupCompleteRequest(
        LocalDate nextFollowupDate,

        @Size(max = 500, message = "Remarks must be at most 500 characters")
        String remarks
) {
}
