package io.aireservas.core.booking.api.dto;

import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CancelBookingRequest(
    UUID changedByUserId,

    @Size(max = 220, message = "El motivo no puede superar 220 caracteres")
    String reason
) {
}
