package io.aireservas.core.availability.infrastructure;

import io.aireservas.core.availability.domain.TimeOffEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface TimeOffEntryRepository extends JpaRepository<TimeOffEntry, UUID> {

    @Query("""
        SELECT t
        FROM TimeOffEntry t
        WHERE t.staff.id = :staffId
          AND t.active = true
          AND t.startAt < :rangeEnd
          AND t.endAt > :rangeStart
    """)
    List<TimeOffEntry> findActiveOverlappingRange(
        @Param("staffId") UUID staffId,
        @Param("rangeStart") Instant rangeStart,
        @Param("rangeEnd") Instant rangeEnd
    );
}
