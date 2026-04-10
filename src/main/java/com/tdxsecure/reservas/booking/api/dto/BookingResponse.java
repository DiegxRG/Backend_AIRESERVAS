package io.aireservas.core.booking.api.dto;

import java.time.Instant;
import java.util.UUID;

public record BookingResponse(
    UUID id,
    UUID clientUserId,
    String clientEmail,
    UUID staffId,
    String staffName,
    UUID serviceId,
    String serviceName,
    UUID locationId,
    String locationName,
    Instant startAt,
    Instant endAt,
    String status,
    String notes
) {
}
