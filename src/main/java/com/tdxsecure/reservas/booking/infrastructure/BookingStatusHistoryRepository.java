package io.aireservas.core.booking.infrastructure;

import io.aireservas.core.booking.domain.BookingStatusHistoryEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BookingStatusHistoryRepository extends JpaRepository<BookingStatusHistoryEntry, UUID> {
    List<BookingStatusHistoryEntry> findByBookingIdOrderByChangedAtDesc(UUID bookingId);
}
