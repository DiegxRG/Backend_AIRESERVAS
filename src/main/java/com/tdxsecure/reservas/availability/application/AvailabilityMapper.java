package io.aireservas.core.availability.application;

import io.aireservas.core.availability.api.dto.AvailabilityBreakResponse;
import io.aireservas.core.availability.api.dto.AvailabilityRuleResponse;
import io.aireservas.core.availability.api.dto.HolidayResponse;
import io.aireservas.core.availability.api.dto.TimeOffResponse;
import io.aireservas.core.availability.domain.AvailabilityBreak;
import io.aireservas.core.availability.domain.AvailabilityRule;
import io.aireservas.core.availability.domain.Holiday;
import io.aireservas.core.availability.domain.TimeOffEntry;

public final class AvailabilityMapper {

    private AvailabilityMapper() {
    }

    public static AvailabilityRuleResponse toResponse(AvailabilityRule rule) {
        return new AvailabilityRuleResponse(
            rule.getId(),
            rule.getStaff().getId(),
            rule.getStaff().getFullName(),
            Integer.valueOf(rule.getDayOfWeek()),
            rule.getStartTime(),
            rule.getEndTime(),
            rule.getSlotIntervalMinutes(),
            rule.isActive()
        );
    }

    public static AvailabilityBreakResponse toResponse(AvailabilityBreak item) {
        return new AvailabilityBreakResponse(
            item.getId(),
            item.getStaff().getId(),
            item.getStaff().getFullName(),
            Integer.valueOf(item.getDayOfWeek()),
            item.getStartTime(),
            item.getEndTime(),
            item.getDescription(),
            item.isActive()
        );
    }

    public static TimeOffResponse toResponse(TimeOffEntry entry) {
        return new TimeOffResponse(
            entry.getId(),
            entry.getStaff().getId(),
            entry.getStaff().getFullName(),
            entry.getStartAt(),
            entry.getEndAt(),
            entry.getReason(),
            entry.isAllDay(),
            entry.isActive()
        );
    }

    public static HolidayResponse toResponse(Holiday holiday) {
        return new HolidayResponse(
            holiday.getId(),
            holiday.getHolidayDate(),
            holiday.getName(),
            holiday.getLocation() == null ? null : holiday.getLocation().getId(),
            holiday.getLocation() == null ? null : holiday.getLocation().getName(),
            holiday.isRecurring(),
            holiday.isActive()
        );
    }
}
