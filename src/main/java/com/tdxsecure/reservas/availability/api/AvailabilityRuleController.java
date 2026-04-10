package io.aireservas.core.availability.api;

import io.aireservas.core.availability.api.dto.AvailabilityRuleResponse;
import io.aireservas.core.availability.api.dto.CreateAvailabilityRuleRequest;
import io.aireservas.core.availability.api.dto.UpdateAvailabilityRuleRequest;
import io.aireservas.core.availability.application.AvailabilityRuleService;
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
@RequestMapping("/api/v1/availability-rules")
public class AvailabilityRuleController {

    private final AvailabilityRuleService availabilityRuleService;

    public AvailabilityRuleController(AvailabilityRuleService availabilityRuleService) {
        this.availabilityRuleService = availabilityRuleService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_NEGOCIO')")
    public AvailabilityRuleResponse create(@Valid @RequestBody CreateAvailabilityRuleRequest request) {
        return availabilityRuleService.create(request);
    }

    @GetMapping
    public List<AvailabilityRuleResponse> findAll() {
        return availabilityRuleService.findAll();
    }

    @GetMapping("/{id}")
    public AvailabilityRuleResponse findById(@PathVariable UUID id) {
        return availabilityRuleService.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_NEGOCIO')")
    public AvailabilityRuleResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateAvailabilityRuleRequest request) {
        return availabilityRuleService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public void delete(@PathVariable UUID id) {
        availabilityRuleService.delete(id);
    }
}
