package io.aireservas.core.staff.api.dto;

import java.util.UUID;

public record StaffResponse(
    UUID id,
    String fullName,
    String email,
    String phone,
    UUID locationId,
    String locationName,
    boolean active
) {
}
