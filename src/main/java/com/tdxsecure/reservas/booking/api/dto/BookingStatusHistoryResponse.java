package io.aireservas.core.booking.api.dto;

import java.time.Instant;
import java.util.UUID;

public record BookingStatusHistoryResponse(
    UUID id,
    String previousStatus,
    String newStatus,
    UUID changedByUserId,
    String changedByUserEmail,
    String reason,
    Instant changedAt
) {
}
