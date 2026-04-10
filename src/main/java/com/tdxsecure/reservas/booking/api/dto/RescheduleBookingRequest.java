package io.aireservas.core.booking.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record RescheduleBookingRequest(
    @NotNull(message = "La fecha/hora nueva de inicio es obligatoria")
    Instant newStartAt,

    UUID changedByUserId,

    @Size(max = 220, message = "El motivo no puede superar 220 caracteres")
    String reason
) {
}
