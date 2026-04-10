package io.aireservas.core.availability.application;

import io.aireservas.core.availability.api.dto.AvailabilitySlotResponse;
import io.aireservas.core.availability.domain.AvailabilityBreak;
import io.aireservas.core.availability.domain.AvailabilityRule;
import io.aireservas.core.availability.domain.TimeOffEntry;
import io.aireservas.core.availability.infrastructure.AvailabilityBreakRepository;
import io.aireservas.core.availability.infrastructure.AvailabilityRuleRepository;
import io.aireservas.core.availability.infrastructure.HolidayRepository;
import io.aireservas.core.availability.infrastructure.TimeOffEntryRepository;
import io.aireservas.core.booking.domain.Booking;
import io.aireservas.core.booking.domain.BookingStatus;
import io.aireservas.core.booking.infrastructure.BookingRepository;
import io.aireservas.core.catalog.domain.BusinessService;
import io.aireservas.core.catalog.infrastructure.BusinessServiceRepository;
import io.aireservas.core.location.domain.Location;
import io.aireservas.core.location.infrastructure.LocationRepository;
import io.aireservas.core.staff.domain.StaffMember;
import io.aireservas.core.staff.infrastructure.StaffMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class AvailabilitySlotService {

    private static final Set<BookingStatus> ACTIVE_BOOKING_STATUSES = Set.of(BookingStatus.CONFIRMED);
    private static final DateTimeFormatter LOCAL_DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final AvailabilityRuleRepository availabilityRuleRepository;
    private final AvailabilityBreakRepository availabilityBreakRepository;
    private final TimeOffEntryRepository timeOffEntryRepository;
    private final HolidayRepository holidayRepository;
    private final BookingRepository bookingRepository;
    private final StaffMemberRepository staffMemberRepository;
    private final BusinessServiceRepository businessServiceRepository;
    private final LocationRepository locationRepository;

    public AvailabilitySlotService(
        AvailabilityRuleRepository availabilityRuleRepository,
        AvailabilityBreakRepository availabilityBreakRepository,
        TimeOffEntryRepository timeOffEntryRepository,
        HolidayRepository holidayRepository,
        BookingRepository bookingRepository,
        StaffMemberRepository staffMemberRepository,
        BusinessServiceRepository businessServiceRepository,
        LocationRepository locationRepository
    ) {
        this.availabilityRuleRepository = availabilityRuleRepository;
        this.availabilityBreakRepository = availabilityBreakRepository;
        this.timeOffEntryRepository = timeOffEntryRepository;
        this.holidayRepository = holidayRepository;
        this.bookingRepository = bookingRepository;
        this.staffMemberRepository = staffMemberRepository;
        this.businessServiceRepository = businessServiceRepository;
        this.locationRepository = locationRepository;
    }

    @Transactional(readOnly = true)
    public List<AvailabilitySlotResponse> getSlots(UUID staffId, UUID serviceId, UUID locationId, LocalDate date) {
        StaffMember staff = getStaffOrThrow(staffId);
        BusinessService businessService = getServiceOrThrow(serviceId);
        Location location = getLocationOrThrow(locationId);

        validateEntities(staff, businessService, location);

        ZoneId zone = ZoneId.of(location.getTimezone());
        short dayOfWeek = (short) date.getDayOfWeek().getValue();

        if (!holidayRepository.findActiveByDateAndLocationOrGlobal(date, locationId).isEmpty()) {
            return List.of();
        }

        List<AvailabilityRule> rules = availabilityRuleRepository
            .findByStaffIdAndDayOfWeekAndActiveTrueOrderByStartTimeAsc(staffId, dayOfWeek);
        if (rules.isEmpty()) {
            return List.of();
        }

        List<AvailabilityBreak> breaks = availabilityBreakRepository
            .findByStaffIdAndDayOfWeekAndActiveTrueOrderByStartTimeAsc(staffId, dayOfWeek);

        Instant dayStart = date.atStartOfDay(zone).toInstant();
        Instant dayEnd = date.plusDays(1).atStartOfDay(zone).toInstant();

        List<TimeOffEntry> timeOffEntries = timeOffEntryRepository.findActiveOverlappingRange(staffId, dayStart, dayEnd);
        List<Booking> bookings = bookingRepository.findOverlappingBookings(staffId, dayStart, dayEnd, ACTIVE_BOOKING_STATUSES);

        int serviceDurationMinutes = businessService.getDurationMinutes();
        List<AvailabilitySlotResponse> slots = new ArrayList<>();

        for (AvailabilityRule rule : rules) {
            LocalTime cursor = rule.getStartTime();
            while (!cursor.plusMinutes(serviceDurationMinutes).isAfter(rule.getEndTime())) {
                LocalDateTime startLocalDateTime = LocalDateTime.of(date, cursor);
                LocalDateTime endLocalDateTime = startLocalDateTime.plusMinutes(serviceDurationMinutes);
                LocalTime slotStartLocalTime = cursor;
                LocalTime slotEndLocalTime = cursor.plusMinutes(serviceDurationMinutes);

                boolean overlapsBreak = breaks.stream().anyMatch(breakItem ->
                    isOverlappingLocalTimeRange(slotStartLocalTime, slotEndLocalTime, breakItem.getStartTime(), breakItem.getEndTime())
                );
                if (overlapsBreak) {
                    cursor = cursor.plusMinutes(rule.getSlotIntervalMinutes());
                    continue;
                }

                Instant slotStart = startLocalDateTime.atZone(zone).toInstant();
                Instant slotEnd = endLocalDateTime.atZone(zone).toInstant();

                boolean overlapsTimeOff = timeOffEntries.stream().anyMatch(timeOff ->
                    isOverlappingInstantRange(slotStart, slotEnd, timeOff.getStartAt(), timeOff.getEndAt())
                );
                if (overlapsTimeOff) {
                    cursor = cursor.plusMinutes(rule.getSlotIntervalMinutes());
                    continue;
                }

                boolean overlapsBooking = bookings.stream().anyMatch(booking ->
                    isOverlappingInstantRange(slotStart, slotEnd, booking.getStartAt(), booking.getEndAt())
                );
                if (!overlapsBooking) {
                    slots.add(new AvailabilitySlotResponse(
                        staffId,
                        serviceId,
                        locationId,
                        slotStart,
                        slotEnd,
                        zone.getId(),
                        startLocalDateTime.format(LOCAL_DATE_TIME_FORMAT),
                        endLocalDateTime.format(LOCAL_DATE_TIME_FORMAT)
                    ));
                }

                cursor = cursor.plusMinutes(rule.getSlotIntervalMinutes());
            }
        }

        return slots;
    }

    private StaffMember getStaffOrThrow(UUID id) {
        return staffMemberRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("No existe el staff solicitado"));
    }

    private BusinessService getServiceOrThrow(UUID id) {
        return businessServiceRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("No existe el servicio solicitado"));
    }

    private Location getLocationOrThrow(UUID id) {
        return locationRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("No existe el local solicitado"));
    }

    private void validateEntities(StaffMember staff, BusinessService businessService, Location location) {
        if (!staff.isActive()) {
            throw new IllegalArgumentException("El staff seleccionado no esta activo");
        }
        if (!businessService.isActive()) {
            throw new IllegalArgumentException("El servicio seleccionado no esta activo");
        }
        if (!location.isActive()) {
            throw new IllegalArgumentException("El local seleccionado no esta activo");
        }
        if (!staff.getLocation().getId().equals(location.getId())) {
            throw new IllegalArgumentException("El staff no pertenece al local seleccionado");
        }
    }

    private boolean isOverlappingInstantRange(Instant startA, Instant endA, Instant startB, Instant endB) {
        return startA.isBefore(endB) && endA.isAfter(startB);
    }

    private boolean isOverlappingLocalTimeRange(LocalTime startA, LocalTime endA, LocalTime startB, LocalTime endB) {
        return startA.isBefore(endB) && endA.isAfter(startB);
    }
}
