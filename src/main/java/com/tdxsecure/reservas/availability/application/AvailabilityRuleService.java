package io.aireservas.core.availability.application;

import io.aireservas.core.availability.api.dto.AvailabilityRuleResponse;
import io.aireservas.core.availability.api.dto.CreateAvailabilityRuleRequest;
import io.aireservas.core.availability.api.dto.UpdateAvailabilityRuleRequest;
import io.aireservas.core.availability.domain.AvailabilityRule;
import io.aireservas.core.availability.infrastructure.AvailabilityRuleRepository;
import io.aireservas.core.staff.domain.StaffMember;
import io.aireservas.core.staff.infrastructure.StaffMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AvailabilityRuleService {

    private final AvailabilityRuleRepository availabilityRuleRepository;
    private final StaffMemberRepository staffMemberRepository;

    public AvailabilityRuleService(
        AvailabilityRuleRepository availabilityRuleRepository,
        StaffMemberRepository staffMemberRepository
    ) {
        this.availabilityRuleRepository = availabilityRuleRepository;
        this.staffMemberRepository = staffMemberRepository;
    }

    @Transactional
    public AvailabilityRuleResponse create(CreateAvailabilityRuleRequest request) {
        StaffMember staff = getStaffOrThrow(request.staffId());
        validateTimeRange(request.startTime(), request.endTime(), "El rango horario de disponibilidad es invalido");

        AvailabilityRule rule = new AvailabilityRule();
        applyValues(rule, staff, request.dayOfWeek(), request.startTime(), request.endTime(), request.slotIntervalMinutes(), request.active());

        return AvailabilityMapper.toResponse(availabilityRuleRepository.save(rule));
    }

    @Transactional(readOnly = true)
    public List<AvailabilityRuleResponse> findAll() {
        return availabilityRuleRepository.findAll().stream().map(AvailabilityMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AvailabilityRuleResponse findById(UUID id) {
        return AvailabilityMapper.toResponse(getRuleOrThrow(id));
    }

    @Transactional
    public AvailabilityRuleResponse update(UUID id, UpdateAvailabilityRuleRequest request) {
        StaffMember staff = getStaffOrThrow(request.staffId());
        validateTimeRange(request.startTime(), request.endTime(), "El rango horario de disponibilidad es invalido");

        AvailabilityRule rule = getRuleOrThrow(id);
        applyValues(rule, staff, request.dayOfWeek(), request.startTime(), request.endTime(), request.slotIntervalMinutes(), request.active());

        return AvailabilityMapper.toResponse(availabilityRuleRepository.save(rule));
    }

    @Transactional
    public void delete(UUID id) {
        availabilityRuleRepository.delete(getRuleOrThrow(id));
    }

    private AvailabilityRule getRuleOrThrow(UUID id) {
        return availabilityRuleRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("No existe la regla de disponibilidad solicitada"));
    }

    private StaffMember getStaffOrThrow(UUID id) {
        return staffMemberRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("No existe el staff solicitado"));
    }

    private void applyValues(
        AvailabilityRule rule,
        StaffMember staff,
        Integer dayOfWeek,
        java.time.LocalTime startTime,
        java.time.LocalTime endTime,
        Integer slotIntervalMinutes,
        Boolean active
    ) {
        rule.setStaff(staff);
        rule.setDayOfWeek(dayOfWeek.shortValue());
        rule.setStartTime(startTime);
        rule.setEndTime(endTime);
        rule.setSlotIntervalMinutes(slotIntervalMinutes);
        rule.setActive(active == null || active);
    }

    private void validateTimeRange(java.time.LocalTime startTime, java.time.LocalTime endTime, String message) {
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException(message);
        }
    }
}
