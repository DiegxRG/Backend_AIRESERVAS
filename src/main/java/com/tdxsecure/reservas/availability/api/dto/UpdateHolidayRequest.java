package io.aireservas.core.availability.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record UpdateHolidayRequest(
    @NotNull(message = "La fecha es obligatoria")
    LocalDate holidayDate,

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120, message = "El nombre no puede superar 120 caracteres")
    String name,

    UUID locationId,
    Boolean recurring,
    Boolean active
) {
}
