package com.dalal.auth_service.dto;

import java.util.UUID;

public record MeResponse(
    UUID id,
    String name,
    String email,
    String role
) {
}
