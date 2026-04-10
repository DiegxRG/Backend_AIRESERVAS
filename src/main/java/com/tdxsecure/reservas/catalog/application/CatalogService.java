package io.aireservas.core.catalog.application;

import io.aireservas.core.catalog.api.dto.BusinessServiceResponse;
import io.aireservas.core.catalog.api.dto.CreateBusinessServiceRequest;
import io.aireservas.core.catalog.api.dto.UpdateBusinessServiceRequest;
import io.aireservas.core.catalog.domain.BusinessService;
import io.aireservas.core.catalog.infrastructure.BusinessServiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CatalogService {

    private final BusinessServiceRepository businessServiceRepository;

    public CatalogService(BusinessServiceRepository businessServiceRepository) {
        this.businessServiceRepository = businessServiceRepository;
    }

    @Transactional
    public BusinessServiceResponse create(CreateBusinessServiceRequest request) {
        BusinessService service = new BusinessService();
        applyValues(service, request.name(), request.description(), request.durationMinutes(), request.price(), request.active());

        BusinessService saved = businessServiceRepository.save(service);
        return BusinessServiceMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<BusinessServiceResponse> findAll() {
        return businessServiceRepository.findAll().stream().map(BusinessServiceMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BusinessServiceResponse findById(UUID id) {
        return BusinessServiceMapper.toResponse(getServiceOrThrow(id));
    }

    @Transactional
    public BusinessServiceResponse update(UUID id, UpdateBusinessServiceRequest request) {
        BusinessService service = getServiceOrThrow(id);
        applyValues(service, request.name(), request.description(), request.durationMinutes(), request.price(), request.active());

        BusinessService updated = businessServiceRepository.save(service);
        return BusinessServiceMapper.toResponse(updated);
    }

    @Transactional
    public void delete(UUID id) {
        BusinessService service = getServiceOrThrow(id);
        businessServiceRepository.delete(service);
    }

    private BusinessService getServiceOrThrow(UUID id) {
        return businessServiceRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("No existe el servicio solicitado"));
    }

    private void applyValues(
        BusinessService service,
        String name,
        String description,
        Integer durationMinutes,
        java.math.BigDecimal price,
        Boolean active
    ) {
        service.setName(name.trim());
        service.setDescription(toNullIfBlank(description));
        service.setDurationMinutes(durationMinutes);
        service.setPrice(price);
        service.setActive(active == null || active);
    }

    private String toNullIfBlank(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
