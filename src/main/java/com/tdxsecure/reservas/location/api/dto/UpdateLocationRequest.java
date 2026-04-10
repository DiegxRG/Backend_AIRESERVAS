package io.aireservas.core.location.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateLocationRequest(
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120, message = "El nombre no puede superar 120 caracteres")
    String name,

    @Size(max = 220, message = "La direccion no puede superar 220 caracteres")
    String address,

    @Size(max = 30, message = "El telefono no puede superar 30 caracteres")
    String phone,

    @NotBlank(message = "La zona horaria es obligatoria")
    @Size(max = 60, message = "La zona horaria no puede superar 60 caracteres")
    String timezone,

    Boolean active
) {
}
