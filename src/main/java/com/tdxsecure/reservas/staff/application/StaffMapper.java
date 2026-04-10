package io.aireservas.core.staff.application;

import io.aireservas.core.staff.api.dto.StaffResponse;
import io.aireservas.core.staff.domain.StaffMember;

public final class StaffMapper {

    private StaffMapper() {
    }

    public static StaffResponse toResponse(StaffMember staffMember) {
        return new StaffResponse(
            staffMember.getId(),
            staffMember.getFullName(),
            staffMember.getEmail(),
            staffMember.getPhone(),
            staffMember.getLocation().getId(),
            staffMember.getLocation().getName(),
            staffMember.isActive()
        );
    }
}
