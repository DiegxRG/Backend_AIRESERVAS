package io.aireservas.core.catalog.application;

import io.aireservas.core.catalog.api.dto.BusinessServiceResponse;
import io.aireservas.core.catalog.domain.BusinessService;

public final class BusinessServiceMapper {

    private BusinessServiceMapper() {
    }

    public static BusinessServiceResponse toResponse(BusinessService service) {
        return new BusinessServiceResponse(
            service.getId(),
            service.getName(),
            service.getDescription(),
            service.getDurationMinutes(),
            service.getPrice(),
            service.isActive()
        );
    }
}
