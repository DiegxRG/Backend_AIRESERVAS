package io.aireservas.core.booking.infrastructure;

import io.aireservas.core.booking.domain.Booking;
import io.aireservas.core.booking.domain.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {

    @Query("""
        SELECT COUNT(b) > 0
        FROM Booking b
        WHERE b.staff.id = :staffId
          AND b.status IN :activeStatuses
          AND b.startAt < :endAt
          AND b.endAt > :startAt
    """)
    boolean existsOverlappingBooking(
        @Param("staffId") UUID staffId,
        @Param("startAt") Instant startAt,
        @Param("endAt") Instant endAt,
        @Param("activeStatuses") Collection<BookingStatus> activeStatuses
    );

    @Query("""
        SELECT COUNT(b) > 0
        FROM Booking b
        WHERE b.staff.id = :staffId
          AND b.id <> :bookingId
          AND b.status IN :activeStatuses
          AND b.startAt < :endAt
          AND b.endAt > :startAt
    """)
    boolean existsOverlappingBookingExcludingId(
        @Param("staffId") UUID staffId,
        @Param("bookingId") UUID bookingId,
        @Param("startAt") Instant startAt,
        @Param("endAt") Instant endAt,
        @Param("activeStatuses") Collection<BookingStatus> activeStatuses
    );

    @Query("""
        SELECT b
        FROM Booking b
        WHERE b.staff.id = :staffId
          AND b.status IN :activeStatuses
          AND b.startAt < :rangeEnd
          AND b.endAt > :rangeStart
        ORDER BY b.startAt ASC
    """)
    List<Booking> findOverlappingBookings(
        @Param("staffId") UUID staffId,
        @Param("rangeStart") Instant rangeStart,
        @Param("rangeEnd") Instant rangeEnd,
        @Param("activeStatuses") Collection<BookingStatus> activeStatuses
    );

    Optional<Booking> findByIdempotencyKey(String idempotencyKey);
}
