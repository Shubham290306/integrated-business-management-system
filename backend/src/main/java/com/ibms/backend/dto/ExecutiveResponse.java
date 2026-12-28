package com.ibms.backend.dto;

public record ExecutiveResponse(
        Long id,
        String fullName,
        String email,
        String roleName
) {
}
