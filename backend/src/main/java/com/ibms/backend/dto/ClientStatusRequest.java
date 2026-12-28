package com.ibms.backend.dto;

import com.ibms.backend.model.enums.ClientStatus;
import jakarta.validation.constraints.NotNull;

public record ClientStatusRequest(
        @NotNull(message = "Client status is required")
        ClientStatus status
) {
}
