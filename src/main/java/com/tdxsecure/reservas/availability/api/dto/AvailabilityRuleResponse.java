package io.aireservas.core.availability.api.dto;

import java.time.LocalTime;
import java.util.UUID;

public record AvailabilityRuleResponse(
    UUID id,
    UUID staffId,
    String staffName,
    Integer dayOfWeek,
    LocalTime startTime,
    LocalTime endTime,
    Integer slotIntervalMinutes,
    boolean active
) {
}
