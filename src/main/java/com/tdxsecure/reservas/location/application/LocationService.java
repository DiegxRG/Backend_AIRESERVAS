package io.aireservas.core.location.application;

import io.aireservas.core.location.api.dto.CreateLocationRequest;
import io.aireservas.core.location.api.dto.LocationResponse;
import io.aireservas.core.location.api.dto.UpdateLocationRequest;
import io.aireservas.core.location.domain.Location;
import io.aireservas.core.location.infrastructure.LocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class LocationService {

    private final LocationRepository locationRepository;

    public LocationService(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    @Transactional
    public LocationResponse create(CreateLocationRequest request) {
        Location location = new Location();
        applyValues(location, request.name(), request.address(), request.phone(), request.timezone(), request.active());

        Location saved = locationRepository.save(location);
        return LocationMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<LocationResponse> findAll() {
        return locationRepository.findAll().stream().map(LocationMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public LocationResponse findById(UUID id) {
        return LocationMapper.toResponse(getLocationOrThrow(id));
    }

    @Transactional
    public LocationResponse update(UUID id, UpdateLocationRequest request) {
        Location location = getLocationOrThrow(id);
        applyValues(location, request.name(), request.address(), request.phone(), request.timezone(), request.active());

        Location updated = locationRepository.save(location);
        return LocationMapper.toResponse(updated);
    }

    @Transactional
    public void delete(UUID id) {
        Location location = getLocationOrThrow(id);
        locationRepository.delete(location);
    }

    public Location getLocationOrThrow(UUID id) {
        return locationRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("No existe el local solicitado"));
    }

    private void applyValues(
        Location location,
        String name,
        String address,
        String phone,
        String timezone,
        Boolean active
    ) {
        location.setName(name.trim());
        location.setAddress(toNullIfBlank(address));
        location.setPhone(toNullIfBlank(phone));
        location.setTimezone(timezone.trim());
        location.setActive(active == null || active);
    }

    private String toNullIfBlank(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
