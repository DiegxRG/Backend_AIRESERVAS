package io.aireservas.core.availability.api;

import io.aireservas.core.availability.api.dto.CreateHolidayRequest;
import io.aireservas.core.availability.api.dto.HolidayResponse;
import io.aireservas.core.availability.api.dto.UpdateHolidayRequest;
import io.aireservas.core.availability.application.HolidayService;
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
@RequestMapping("/api/v1/holidays")
public class HolidayController {

    private final HolidayService holidayService;

    public HolidayController(HolidayService holidayService) {
        this.holidayService = holidayService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_NEGOCIO')")
    public HolidayResponse create(@Valid @RequestBody CreateHolidayRequest request) {
        return holidayService.create(request);
    }

    @GetMapping
    public List<HolidayResponse> findAll() {
        return holidayService.findAll();
    }

    @GetMapping("/{id}")
    public HolidayResponse findById(@PathVariable UUID id) {
        return holidayService.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_NEGOCIO')")
    public HolidayResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateHolidayRequest request) {
        return holidayService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public void delete(@PathVariable UUID id) {
        holidayService.delete(id);
    }
}
