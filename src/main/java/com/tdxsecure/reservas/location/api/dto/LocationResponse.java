package io.aireservas.core.location.api.dto;

import java.util.UUID;

public record LocationResponse(
    UUID id,
    String name,
    String address,
    String phone,
    String timezone,
    boolean active
) {
}
