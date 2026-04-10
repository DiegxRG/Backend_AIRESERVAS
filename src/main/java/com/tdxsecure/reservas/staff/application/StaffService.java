package io.aireservas.core.staff.application;

import io.aireservas.core.location.application.LocationService;
import io.aireservas.core.location.domain.Location;
import io.aireservas.core.staff.api.dto.CreateStaffRequest;
import io.aireservas.core.staff.api.dto.StaffResponse;
import io.aireservas.core.staff.api.dto.UpdateStaffRequest;
import io.aireservas.core.staff.domain.StaffMember;
import io.aireservas.core.staff.infrastructure.StaffMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class StaffService {

    private final StaffMemberRepository staffMemberRepository;
    private final LocationService locationService;

    public StaffService(StaffMemberRepository staffMemberRepository, LocationService locationService) {
        this.staffMemberRepository = staffMemberRepository;
        this.locationService = locationService;
    }

    @Transactional
    public StaffResponse create(CreateStaffRequest request) {
        Location location = locationService.getLocationOrThrow(request.locationId());

        StaffMember staffMember = new StaffMember();
        applyValues(
            staffMember,
            request.fullName(),
            request.email(),
            request.phone(),
            location,
            request.active()
        );

        StaffMember saved = staffMemberRepository.save(staffMember);
        return StaffMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<StaffResponse> findAll() {
        return staffMemberRepository.findAll().stream().map(StaffMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public StaffResponse findById(UUID id) {
        return StaffMapper.toResponse(getStaffOrThrow(id));
    }

    @Transactional
    public StaffResponse update(UUID id, UpdateStaffRequest request) {
        StaffMember staffMember = getStaffOrThrow(id);
        Location location = locationService.getLocationOrThrow(request.locationId());

        applyValues(
            staffMember,
            request.fullName(),
            request.email(),
            request.phone(),
            location,
            request.active()
        );

        StaffMember updated = staffMemberRepository.save(staffMember);
        return StaffMapper.toResponse(updated);
    }

    @Transactional
    public void delete(UUID id) {
        StaffMember staffMember = getStaffOrThrow(id);
        staffMemberRepository.delete(staffMember);
    }

    private StaffMember getStaffOrThrow(UUID id) {
        return staffMemberRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("No existe el miembro del staff solicitado"));
    }

    private void applyValues(
        StaffMember staffMember,
        String fullName,
        String email,
        String phone,
        Location location,
        Boolean active
    ) {
        staffMember.setFullName(fullName.trim());
        staffMember.setEmail(toNullIfBlank(email));
        staffMember.setPhone(toNullIfBlank(phone));
        staffMember.setLocation(location);
        staffMember.setActive(active == null || active);
    }

    private String toNullIfBlank(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
