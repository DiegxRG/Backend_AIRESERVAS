package io.aireservas.core.availability.application;

import io.aireservas.core.availability.api.dto.CreateHolidayRequest;
import io.aireservas.core.availability.api.dto.HolidayResponse;
import io.aireservas.core.availability.api.dto.UpdateHolidayRequest;
import io.aireservas.core.availability.domain.Holiday;
import io.aireservas.core.availability.infrastructure.HolidayRepository;
import io.aireservas.core.location.domain.Location;
import io.aireservas.core.location.infrastructure.LocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class HolidayService {

    private final HolidayRepository holidayRepository;
    private final LocationRepository locationRepository;

    public HolidayService(HolidayRepository holidayRepository, LocationRepository locationRepository) {
        this.holidayRepository = holidayRepository;
        this.locationRepository = locationRepository;
    }

    @Transactional
    public HolidayResponse create(CreateHolidayRequest request) {
        Holiday holiday = new Holiday();
        applyValues(holiday, request.holidayDate(), request.name(), request.locationId(), request.recurring(), request.active());

        return AvailabilityMapper.toResponse(holidayRepository.save(holiday));
    }

    @Transactional(readOnly = true)
    public List<HolidayResponse> findAll() {
        return holidayRepository.findAll().stream().map(AvailabilityMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public HolidayResponse findById(UUID id) {
        return AvailabilityMapper.toResponse(getHolidayOrThrow(id));
    }

    @Transactional
    public HolidayResponse update(UUID id, UpdateHolidayRequest request) {
        Holiday holiday = getHolidayOrThrow(id);
        applyValues(holiday, request.holidayDate(), request.name(), request.locationId(), request.recurring(), request.active());

        return AvailabilityMapper.toResponse(holidayRepository.save(holiday));
    }

    @Transactional
    public void delete(UUID id) {
        holidayRepository.delete(getHolidayOrThrow(id));
    }

    private Holiday getHolidayOrThrow(UUID id) {
        return holidayRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("No existe el feriado solicitado"));
    }

    private Location getLocationOrThrow(UUID id) {
        return locationRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("No existe el local solicitado para el feriado"));
    }

    private void applyValues(
        Holiday holiday,
        java.time.LocalDate holidayDate,
        String name,
        UUID locationId,
        Boolean recurring,
        Boolean active
    ) {
        holiday.setHolidayDate(holidayDate);
        holiday.setName(name.trim());
        holiday.setLocation(locationId == null ? null : getLocationOrThrow(locationId));
        holiday.setRecurring(recurring != null && recurring);
        holiday.setActive(active == null || active);
    }
}
