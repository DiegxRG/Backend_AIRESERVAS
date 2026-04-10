package io.aireservas.core.availability.infrastructure;

import io.aireservas.core.availability.domain.AvailabilityBreak;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AvailabilityBreakRepository extends JpaRepository<AvailabilityBreak, UUID> {
    List<AvailabilityBreak> findByStaffIdAndDayOfWeekAndActiveTrueOrderByStartTimeAsc(UUID staffId, Short dayOfWeek);
}
