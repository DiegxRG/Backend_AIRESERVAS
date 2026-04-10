package io.aireservas.core.availability.api.dto;

import java.time.LocalDate;
import java.util.UUID;

public record HolidayResponse(
    UUID id,
    LocalDate holidayDate,
    String name,
    UUID locationId,
    String locationName,
    boolean recurring,
    boolean active
) {
}
