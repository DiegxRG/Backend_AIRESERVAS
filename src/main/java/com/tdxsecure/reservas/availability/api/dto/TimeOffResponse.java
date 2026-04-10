package io.aireservas.core.availability.api.dto;

import java.time.Instant;
import java.util.UUID;

public record TimeOffResponse(
    UUID id,
    UUID staffId,
    String staffName,
    Instant startAt,
    Instant endAt,
    String reason,
    boolean allDay,
    boolean active
) {
}
