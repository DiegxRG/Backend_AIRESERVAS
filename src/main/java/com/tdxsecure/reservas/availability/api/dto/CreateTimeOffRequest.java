package io.aireservas.core.availability.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record CreateTimeOffRequest(
    @NotNull(message = "El staff es obligatorio")
    UUID staffId,

    @NotNull(message = "La fecha/hora inicio es obligatoria")
    Instant startAt,

    @NotNull(message = "La fecha/hora fin es obligatoria")
    Instant endAt,

    @Size(max = 200, message = "El motivo no puede superar 200 caracteres")
    String reason,

    Boolean allDay,
    Boolean active
) {
}
