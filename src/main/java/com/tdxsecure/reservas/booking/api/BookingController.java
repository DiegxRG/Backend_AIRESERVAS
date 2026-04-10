package io.aireservas.core.booking.api;

import io.aireservas.core.booking.api.dto.BookingResponse;
import io.aireservas.core.booking.api.dto.BookingStatusHistoryResponse;
import io.aireservas.core.booking.api.dto.CancelBookingRequest;
import io.aireservas.core.booking.api.dto.CreateBookingRequest;
import io.aireservas.core.booking.api.dto.RescheduleBookingRequest;
import io.aireservas.core.booking.application.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('CLIENTE', 'STAFF', 'ADMIN_NEGOCIO', 'SUPER_ADMIN')")
    public BookingResponse create(@Valid @RequestBody CreateBookingRequest request) {
        return bookingService.create(request);
    }

    @GetMapping
    public List<BookingResponse> findAll() {
        return bookingService.findAll();
    }

    @GetMapping("/{id}")
    public BookingResponse findById(@PathVariable UUID id) {
        return bookingService.findById(id);
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('CLIENTE', 'STAFF', 'ADMIN_NEGOCIO', 'SUPER_ADMIN')")
    public BookingResponse cancel(@PathVariable UUID id, @Valid @RequestBody CancelBookingRequest request) {
        return bookingService.cancel(id, request);
    }

    @PatchMapping("/{id}/reschedule")
    @PreAuthorize("hasAnyRole('CLIENTE', 'STAFF', 'ADMIN_NEGOCIO', 'SUPER_ADMIN')")
    public BookingResponse reschedule(@PathVariable UUID id, @Valid @RequestBody RescheduleBookingRequest request) {
        return bookingService.reschedule(id, request);
    }

    @GetMapping("/{id}/history")
    public List<BookingStatusHistoryResponse> history(@PathVariable UUID id) {
        return bookingService.findHistory(id);
    }
}
