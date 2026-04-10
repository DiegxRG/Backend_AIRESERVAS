package io.aireservas.core.location.infrastructure;

import io.aireservas.core.location.domain.Location;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LocationRepository extends JpaRepository<Location, UUID> {
}
