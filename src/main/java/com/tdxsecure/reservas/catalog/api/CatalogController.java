package io.aireservas.core.catalog.api;

import io.aireservas.core.catalog.api.dto.BusinessServiceResponse;
import io.aireservas.core.catalog.api.dto.CreateBusinessServiceRequest;
import io.aireservas.core.catalog.api.dto.UpdateBusinessServiceRequest;
import io.aireservas.core.catalog.application.CatalogService;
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
@RequestMapping("/api/v1/services")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_NEGOCIO')")
    public BusinessServiceResponse create(@Valid @RequestBody CreateBusinessServiceRequest request) {
        return catalogService.create(request);
    }

    @GetMapping
    public List<BusinessServiceResponse> findAll() {
        return catalogService.findAll();
    }

    @GetMapping("/{id}")
    public BusinessServiceResponse findById(@PathVariable UUID id) {
        return catalogService.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_NEGOCIO')")
    public BusinessServiceResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateBusinessServiceRequest request) {
        return catalogService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public void delete(@PathVariable UUID id) {
        catalogService.delete(id);
    }
}
