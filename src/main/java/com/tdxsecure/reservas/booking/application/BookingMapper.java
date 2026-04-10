package io.aireservas.core.booking.application;

import io.aireservas.core.booking.api.dto.BookingResponse;
import io.aireservas.core.booking.api.dto.BookingStatusHistoryResponse;
import io.aireservas.core.booking.domain.Booking;
import io.aireservas.core.booking.domain.BookingStatusHistoryEntry;

public final class BookingMapper {

    private BookingMapper() {
    }

    public static BookingResponse toResponse(Booking booking) {
        return new BookingResponse(
            booking.getId(),
            booking.getClientUser().getId(),
            booking.getClientUser().getEmail(),
            booking.getStaff().getId(),
            booking.getStaff().getFullName(),
            booking.getService().getId(),
            booking.getService().getName(),
            booking.getLocation().getId(),
            booking.getLocation().getName(),
            booking.getStartAt(),
            booking.getEndAt(),
            booking.getStatus().name(),
            booking.getNotes()
        );
    }

    public static BookingStatusHistoryResponse toHistoryResponse(BookingStatusHistoryEntry entry) {
        return new BookingStatusHistoryResponse(
            entry.getId(),
            entry.getPreviousStatus() == null ? null : entry.getPreviousStatus().name(),
            entry.getNewStatus().name(),
            entry.getChangedByUser() == null ? null : entry.getChangedByUser().getId(),
            entry.getChangedByUser() == null ? null : entry.getChangedByUser().getEmail(),
            entry.getReason(),
            entry.getChangedAt()
        );
    }
}
