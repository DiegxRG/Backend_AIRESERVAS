package io.aireservas.core.catalog.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record BusinessServiceResponse(
    UUID id,
    String name,
    String description,
    Integer durationMinutes,
    BigDecimal price,
    boolean active
) {
}
