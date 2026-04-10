package io.aireservas.core.booking.application;

import io.aireservas.core.booking.api.dto.BookingResponse;
import io.aireservas.core.booking.api.dto.BookingStatusHistoryResponse;
import io.aireservas.core.booking.api.dto.CancelBookingRequest;
import io.aireservas.core.booking.api.dto.CreateBookingRequest;
import io.aireservas.core.booking.api.dto.RescheduleBookingRequest;
import io.aireservas.core.booking.domain.Booking;
import io.aireservas.core.booking.domain.BookingStatus;
import io.aireservas.core.booking.domain.BookingStatusHistoryEntry;
import io.aireservas.core.booking.infrastructure.BookingRepository;
import io.aireservas.core.booking.infrastructure.BookingStatusHistoryRepository;
import io.aireservas.core.catalog.domain.BusinessService;
import io.aireservas.core.catalog.infrastructure.BusinessServiceRepository;
import io.aireservas.core.identity.domain.AppUser;
import io.aireservas.core.identity.infrastructure.AppUserRepository;
import io.aireservas.core.location.domain.Location;
import io.aireservas.core.location.infrastructure.LocationRepository;
import io.aireservas.core.staff.domain.StaffMember;
import io.aireservas.core.staff.infrastructure.StaffMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class BookingService {

    private static final Set<BookingStatus> ACTIVE_STATUSES = Set.of(BookingStatus.CONFIRMED);
    private static final long MIN_ADVANCE_MINUTES = 15;
    private static final long MAX_BOOKING_WINDOW_DAYS = 90;

    private final BookingRepository bookingRepository;
    private final BookingStatusHistoryRepository bookingStatusHistoryRepository;
    private final AppUserRepository appUserRepository;
    private final StaffMemberRepository staffMemberRepository;
    private final BusinessServiceRepository businessServiceRepository;
    private final LocationRepository locationRepository;

    public BookingService(
        BookingRepository bookingRepository,
        BookingStatusHistoryRepository bookingStatusHistoryRepository,
        AppUserRepository appUserRepository,
        StaffMemberRepository staffMemberRepository,
        BusinessServiceRepository businessServiceRepository,
        LocationRepository locationRepository
    ) {
        this.bookingRepository = bookingRepository;
        this.bookingStatusHistoryRepository = bookingStatusHistoryRepository;
        this.appUserRepository = appUserRepository;
        this.staffMemberRepository = staffMemberRepository;
        this.businessServiceRepository = businessServiceRepository;
        this.locationRepository = locationRepository;
    }

    @Transactional
    public BookingResponse create(CreateBookingRequest request) {
        String idempotencyKey = toNullIfBlank(request.idempotencyKey());
        if (idempotencyKey != null) {
            Booking existing = bookingRepository.findByIdempotencyKey(idempotencyKey).orElse(null);
            if (existing != null) {
                return BookingMapper.toResponse(existing);
            }
        }

        AppUser clientUser = getUserOrThrow(request.clientUserId(), "No existe el cliente solicitado");
        StaffMember staff = getStaffOrThrowForUpdate(request.staffId());
        BusinessService service = getBusinessServiceOrThrow(request.serviceId());
        Location location = getLocationOrThrow(request.locationId());

        validateEntitiesForBooking(staff, service, location, request.startAt());

        Instant endAt = request.startAt().plusSeconds(service.getDurationMinutes().longValue() * 60L);
        ensureNoOverlap(staff.getId(), request.startAt(), endAt, null);

        Booking booking = new Booking();
        booking.setClientUser(clientUser);
        booking.setStaff(staff);
        booking.setService(service);
        booking.setLocation(location);
        booking.setStartAt(request.startAt());
        booking.setEndAt(endAt);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setIdempotencyKey(idempotencyKey);
        booking.setNotes(toNullIfBlank(request.notes()));

        Booking saved = bookingRepository.save(booking);
        appendHistory(saved, null, BookingStatus.CONFIRMED, clientUser, "Reserva creada");

        return BookingMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> findAll() {
        return bookingRepository.findAll().stream().map(BookingMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BookingResponse findById(UUID id) {
        return BookingMapper.toResponse(getBookingOrThrow(id));
    }

    @Transactional
    public BookingResponse cancel(UUID id, CancelBookingRequest request) {
        Booking booking = getBookingOrThrow(id);
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalArgumentException("La reserva ya esta cancelada");
        }
        if (booking.getStatus() == BookingStatus.COMPLETED || booking.getStatus() == BookingStatus.NO_SHOW) {
            throw new IllegalArgumentException("No se puede cancelar una reserva finalizada");
        }

        BookingStatus previousStatus = booking.getStatus();
        booking.setStatus(BookingStatus.CANCELLED);
        Booking saved = bookingRepository.save(booking);

        AppUser changedByUser = resolveOptionalUser(request.changedByUserId());
        appendHistory(saved, previousStatus, BookingStatus.CANCELLED, changedByUser, request.reason());

        return BookingMapper.toResponse(saved);
    }

    @Transactional
    public BookingResponse reschedule(UUID id, RescheduleBookingRequest request) {
        Booking booking = getBookingOrThrow(id);
        if (booking.getStatus() == BookingStatus.CANCELLED || booking.getStatus() == BookingStatus.COMPLETED || booking.getStatus() == BookingStatus.NO_SHOW) {
            throw new IllegalArgumentException("No se puede reprogramar una reserva finalizada");
        }

        StaffMember lockedStaff = getStaffOrThrowForUpdate(booking.getStaff().getId());
        validateBookingWindow(request.newStartAt());
        Instant newEndAt = request.newStartAt().plusSeconds(booking.getService().getDurationMinutes().longValue() * 60L);
        ensureNoOverlap(lockedStaff.getId(), request.newStartAt(), newEndAt, booking.getId());

        booking.setStartAt(request.newStartAt());
        booking.setEndAt(newEndAt);
        Booking saved = bookingRepository.save(booking);

        AppUser changedByUser = resolveOptionalUser(request.changedByUserId());
        String reason = toNullIfBlank(request.reason());
        if (reason == null) {
            reason = "Reserva reprogramada";
        }
        appendHistory(saved, saved.getStatus(), saved.getStatus(), changedByUser, reason);

        return BookingMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<BookingStatusHistoryResponse> findHistory(UUID bookingId) {
        getBookingOrThrow(bookingId);
        return bookingStatusHistoryRepository.findByBookingIdOrderByChangedAtDesc(bookingId)
            .stream()
            .map(BookingMapper::toHistoryResponse)
            .toList();
    }

    private Booking getBookingOrThrow(UUID id) {
        return bookingRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("No existe la reserva solicitada"));
    }

    private AppUser getUserOrThrow(UUID id, String message) {
        return appUserRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(message));
    }

    private AppUser resolveOptionalUser(UUID id) {
        if (id == null) {
            return null;
        }
        return getUserOrThrow(id, "No existe el usuario que realiza el cambio");
    }

    private StaffMember getStaffOrThrowForUpdate(UUID id) {
        return staffMemberRepository.findByIdForUpdate(id)
            .orElseThrow(() -> new IllegalArgumentException("No existe el staff solicitado"));
    }

    private BusinessService getBusinessServiceOrThrow(UUID id) {
        return businessServiceRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("No existe el servicio solicitado"));
    }

    private Location getLocationOrThrow(UUID id) {
        return locationRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("No existe el local solicitado"));
    }

    private void validateEntitiesForBooking(StaffMember staff, BusinessService service, Location location, Instant startAt) {
        if (!staff.isActive()) {
            throw new IllegalArgumentException("El staff seleccionado no esta activo");
        }
        if (!service.isActive()) {
            throw new IllegalArgumentException("El servicio seleccionado no esta activo");
        }
        if (!location.isActive()) {
            throw new IllegalArgumentException("El local seleccionado no esta activo");
        }
        if (!staff.getLocation().getId().equals(location.getId())) {
            throw new IllegalArgumentException("El staff no pertenece al local seleccionado");
        }
        validateBookingWindow(startAt);
    }

    private void validateBookingWindow(Instant startAt) {
        Instant now = Instant.now();
        if (startAt.isBefore(now.plusSeconds(MIN_ADVANCE_MINUTES * 60))) {
            throw new IllegalArgumentException("La reserva debe realizarse con al menos 15 minutos de anticipacion");
        }
        if (startAt.isAfter(now.plusSeconds(MAX_BOOKING_WINDOW_DAYS * 24 * 60 * 60))) {
            throw new IllegalArgumentException("La reserva excede la ventana maxima de 90 dias");
        }
    }

    private void ensureNoOverlap(UUID staffId, Instant startAt, Instant endAt, UUID excludingBookingId) {
        boolean overlap = excludingBookingId == null
            ? bookingRepository.existsOverlappingBooking(staffId, startAt, endAt, ACTIVE_STATUSES)
            : bookingRepository.existsOverlappingBookingExcludingId(staffId, excludingBookingId, startAt, endAt, ACTIVE_STATUSES);

        if (overlap) {
            throw new BookingConflictException("El horario ya no esta disponible para ese staff");
        }
    }

    private void appendHistory(
        Booking booking,
        BookingStatus previousStatus,
        BookingStatus newStatus,
        AppUser changedBy,
        String reason
    ) {
        BookingStatusHistoryEntry entry = new BookingStatusHistoryEntry();
        entry.setBooking(booking);
        entry.setPreviousStatus(previousStatus);
        entry.setNewStatus(newStatus);
        entry.setChangedByUser(changedBy);
        entry.setReason(toNullIfBlank(reason));
        bookingStatusHistoryRepository.save(entry);
    }

    private String toNullIfBlank(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
