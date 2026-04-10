package io.aireservas.core.availability.infrastructure;

import io.aireservas.core.availability.domain.AvailabilityRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AvailabilityRuleRepository extends JpaRepository<AvailabilityRule, UUID> {
    List<AvailabilityRule> findByStaffIdAndDayOfWeekAndActiveTrueOrderByStartTimeAsc(UUID staffId, Short dayOfWeek);
}
