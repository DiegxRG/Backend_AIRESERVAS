package io.aireservas.core.availability.api;

import io.aireservas.core.availability.api.dto.AvailabilityBreakResponse;
import io.aireservas.core.availability.api.dto.CreateAvailabilityBreakRequest;
import io.aireservas.core.availability.api.dto.UpdateAvailabilityBreakRequest;
import io.aireservas.core.availability.application.AvailabilityBreakService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/breaks")
public class AvailabilityBreakController {

    private final AvailabilityBreakService availabilityBreakService;

    public AvailabilityBreakController(AvailabilityBreakService availabilityBreakService) {
        this.availabilityBreakService = availabilityBreakService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_NEGOCIO')")
    public AvailabilityBreakResponse create(@Valid @RequestBody CreateAvailabilityBreakRequest request) {
        return availabilityBreakService.create(request);
    }

    @GetMapping
    public List<AvailabilityBreakResponse> findAll() {
        return availabilityBreakService.findAll();
    }

    @GetMapping("/{id}")
    public AvailabilityBreakResponse findById(@PathVariable UUID id) {
        return availabilityBreakService.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_NEGOCIO')")
    public AvailabilityBreakResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateAvailabilityBreakRequest request) {
        return availabilityBreakService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public void delete(@PathVariable UUID id) {
        availabilityBreakService.delete(id);
    }
}
