package io.aireservas.core.staff.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateStaffRequest(
    @NotBlank(message = "El nombre completo es obligatorio")
    @Size(max = 120, message = "El nombre no puede superar 120 caracteres")
    String fullName,

    @Size(max = 120, message = "El correo no puede superar 120 caracteres")
    String email,

    @Size(max = 30, message = "El telefono no puede superar 30 caracteres")
    String phone,

    @NotNull(message = "El local es obligatorio")
    UUID locationId,

    Boolean active
) {
}
