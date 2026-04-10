package io.aireservas.core.availability.application;

import io.aireservas.core.availability.api.dto.CreateTimeOffRequest;
import io.aireservas.core.availability.api.dto.TimeOffResponse;
import io.aireservas.core.availability.api.dto.UpdateTimeOffRequest;
import io.aireservas.core.availability.domain.TimeOffEntry;
import io.aireservas.core.availability.infrastructure.TimeOffEntryRepository;
import io.aireservas.core.staff.domain.StaffMember;
import io.aireservas.core.staff.infrastructure.StaffMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class TimeOffService {

    private final TimeOffEntryRepository timeOffEntryRepository;
    private final StaffMemberRepository staffMemberRepository;

    public TimeOffService(
        TimeOffEntryRepository timeOffEntryRepository,
        StaffMemberRepository staffMemberRepository
    ) {
        this.timeOffEntryRepository = timeOffEntryRepository;
        this.staffMemberRepository = staffMemberRepository;
    }

    @Transactional
    public TimeOffResponse create(CreateTimeOffRequest request) {
        StaffMember staff = getStaffOrThrow(request.staffId());
        validateDateRange(request.startAt(), request.endAt(), "El rango de time off es invalido");

        TimeOffEntry entry = new TimeOffEntry();
        applyValues(entry, staff, request.startAt(), request.endAt(), request.reason(), request.allDay(), request.active());

        return AvailabilityMapper.toResponse(timeOffEntryRepository.save(entry));
    }

    @Transactional(readOnly = true)
    public List<TimeOffResponse> findAll() {
        return timeOffEntryRepository.findAll().stream().map(AvailabilityMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TimeOffResponse findById(UUID id) {
        return AvailabilityMapper.toResponse(getTimeOffOrThrow(id));
    }

    @Transactional
    public TimeOffResponse update(UUID id, UpdateTimeOffRequest request) {
        StaffMember staff = getStaffOrThrow(request.staffId());
        validateDateRange(request.startAt(), request.endAt(), "El rango de time off es invalido");

        TimeOffEntry entry = getTimeOffOrThrow(id);
        applyValues(entry, staff, request.startAt(), request.endAt(), request.reason(), request.allDay(), request.active());

        return AvailabilityMapper.toResponse(timeOffEntryRepository.save(entry));
    }

    @Transactional
    public void delete(UUID id) {
        timeOffEntryRepository.delete(getTimeOffOrThrow(id));
    }

    private TimeOffEntry getTimeOffOrThrow(UUID id) {
        return timeOffEntryRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("No existe el time off solicitado"));
    }

    private StaffMember getStaffOrThrow(UUID id) {
        return staffMemberRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("No existe el staff solicitado"));
    }

    private void applyValues(
        TimeOffEntry entry,
        StaffMember staff,
        Instant startAt,
        Instant endAt,
        String reason,
        Boolean allDay,
        Boolean active
    ) {
        entry.setStaff(staff);
        entry.setStartAt(startAt);
        entry.setEndAt(endAt);
        entry.setReason(toNullIfBlank(reason));
        entry.setAllDay(allDay != null && allDay);
        entry.setActive(active == null || active);
    }

    private void validateDateRange(Instant startAt, Instant endAt, String message) {
        if (!startAt.isBefore(endAt)) {
            throw new IllegalArgumentException(message);
        }
    }

    private String toNullIfBlank(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
