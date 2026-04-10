package io.aireservas.core.identity.api.dto;

import java.util.List;
import java.util.UUID;

public record UserSummaryResponse(
    UUID id,
    String email,
    String fullName,
    List<String> roles
) {
}
