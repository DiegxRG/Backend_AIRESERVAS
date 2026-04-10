package io.aireservas.core.availability.application;

import io.aireservas.core.availability.api.dto.AvailabilityBreakResponse;
import io.aireservas.core.availability.api.dto.CreateAvailabilityBreakRequest;
import io.aireservas.core.availability.api.dto.UpdateAvailabilityBreakRequest;
import io.aireservas.core.availability.domain.AvailabilityBreak;
import io.aireservas.core.availability.infrastructure.AvailabilityBreakRepository;
import io.aireservas.core.staff.domain.StaffMember;
import io.aireservas.core.staff.infrastructure.StaffMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
public class AvailabilityBreakService {

    private final AvailabilityBreakRepository availabilityBreakRepository;
    private final StaffMemberRepository staffMemberRepository;

    public AvailabilityBreakService(
        AvailabilityBreakRepository availabilityBreakRepository,
        StaffMemberRepository staffMemberRepository
    ) {
        this.availabilityBreakRepository = availabilityBreakRepository;
        this.staffMemberRepository = staffMemberRepository;
    }

    @Transactional
    public AvailabilityBreakResponse create(CreateAvailabilityBreakRequest request) {
        StaffMember staff = getStaffOrThrow(request.staffId());
        validateTimeRange(request.startTime(), request.endTime(), "El rango horario del break es invalido");

        AvailabilityBreak item = new AvailabilityBreak();
        applyValues(item, staff, request.dayOfWeek(), request.startTime(), request.endTime(), request.description(), request.active());

        return AvailabilityMapper.toResponse(availabilityBreakRepository.save(item));
    }

    @Transactional(readOnly = true)
    public List<AvailabilityBreakResponse> findAll() {
        return availabilityBreakRepository.findAll().stream().map(AvailabilityMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AvailabilityBreakResponse findById(UUID id) {
        return AvailabilityMapper.toResponse(getBreakOrThrow(id));
    }

    @Transactional
    public AvailabilityBreakResponse update(UUID id, UpdateAvailabilityBreakRequest request) {
        StaffMember staff = getStaffOrThrow(request.staffId());
        validateTimeRange(request.startTime(), request.endTime(), "El rango horario del break es invalido");

        AvailabilityBreak item = getBreakOrThrow(id);
        applyValues(item, staff, request.dayOfWeek(), request.startTime(), request.endTime(), request.description(), request.active());

        return AvailabilityMapper.toResponse(availabilityBreakRepository.save(item));
    }

    @Transactional
    public void delete(UUID id) {
        availabilityBreakRepository.delete(getBreakOrThrow(id));
    }

    private AvailabilityBreak getBreakOrThrow(UUID id) {
        return availabilityBreakRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("No existe el break solicitado"));
    }

    private StaffMember getStaffOrThrow(UUID id) {
        return staffMemberRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("No existe el staff solicitado"));
    }

    private void applyValues(
        AvailabilityBreak item,
        StaffMember staff,
        Integer dayOfWeek,
        LocalTime startTime,
        LocalTime endTime,
        String description,
        Boolean active
    ) {
        item.setStaff(staff);
        item.setDayOfWeek(dayOfWeek.shortValue());
        item.setStartTime(startTime);
        item.setEndTime(endTime);
        item.setDescription(toNullIfBlank(description));
        item.setActive(active == null || active);
    }

    private void validateTimeRange(LocalTime startTime, LocalTime endTime, String message) {
        if (!startTime.isBefore(endTime)) {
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
