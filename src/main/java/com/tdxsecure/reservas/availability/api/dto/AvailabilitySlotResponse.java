package io.aireservas.core.availability.api.dto;

import java.time.Instant;
import java.util.UUID;

public record AvailabilitySlotResponse(
    UUID staffId,
    UUID serviceId,
    UUID locationId,
    Instant startAt,
    Instant endAt,
    String timezone,
    String localStart,
    String localEnd
) {
}
