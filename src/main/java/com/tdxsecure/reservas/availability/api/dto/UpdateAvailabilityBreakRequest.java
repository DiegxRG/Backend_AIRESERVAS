package io.aireservas.core.availability.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;
import java.util.UUID;

public record UpdateAvailabilityBreakRequest(
    @NotNull(message = "El staff es obligatorio")
    UUID staffId,

    @NotNull(message = "El dia de semana es obligatorio")
    @Min(value = 1, message = "El dia de semana debe estar entre 1 y 7")
    @Max(value = 7, message = "El dia de semana debe estar entre 1 y 7")
    Integer dayOfWeek,

    @NotNull(message = "La hora inicio es obligatoria")
    LocalTime startTime,

    @NotNull(message = "La hora fin es obligatoria")
    LocalTime endTime,

    @Size(max = 160, message = "La descripcion no puede superar 160 caracteres")
    String description,

    Boolean active
) {
}
