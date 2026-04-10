package io.aireservas.core.location.application;

import io.aireservas.core.location.api.dto.LocationResponse;
import io.aireservas.core.location.domain.Location;

public final class LocationMapper {

    private LocationMapper() {
    }

    public static LocationResponse toResponse(Location location) {
        return new LocationResponse(
            location.getId(),
            location.getName(),
            location.getAddress(),
            location.getPhone(),
            location.getTimezone(),
            location.isActive()
        );
    }
}
