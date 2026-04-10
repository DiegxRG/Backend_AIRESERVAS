package io.aireservas.core.booking.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record CreateBookingRequest(
    @NotNull(message = "El cliente es obligatorio")
    UUID clientUserId,

    @NotNull(message = "El staff es obligatorio")
    UUID staffId,

    @NotNull(message = "El servicio es obligatorio")
    UUID serviceId,

    @NotNull(message = "El local es obligatorio")
    UUID locationId,

    @NotNull(message = "La fecha/hora de inicio es obligatoria")
    Instant startAt,

    @Size(max = 80, message = "La clave de idempotencia no puede superar 80 caracteres")
    String idempotencyKey,

    @Size(max = 300, message = "Las notas no pueden superar 300 caracteres")
    String notes
) {
}
