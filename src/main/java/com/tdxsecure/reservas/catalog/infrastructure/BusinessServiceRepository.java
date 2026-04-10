package io.aireservas.core.catalog.infrastructure;

import io.aireservas.core.catalog.domain.BusinessService;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BusinessServiceRepository extends JpaRepository<BusinessService, UUID> {
}
