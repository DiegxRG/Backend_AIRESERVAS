package io.aireservas.core.availability.api;

import io.aireservas.core.availability.api.dto.AvailabilitySlotResponse;
import io.aireservas.core.availability.application.AvailabilitySlotService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/availability")
public class AvailabilitySlotController {

    private final AvailabilitySlotService availabilitySlotService;

    public AvailabilitySlotController(AvailabilitySlotService availabilitySlotService) {
        this.availabilitySlotService = availabilitySlotService;
    }

    @GetMapping("/slots")
    public List<AvailabilitySlotResponse> getSlots(
        @RequestParam UUID staffId,
        @RequestParam UUID serviceId,
        @RequestParam UUID locationId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return availabilitySlotService.getSlots(staffId, serviceId, locationId, date);
    }
}
