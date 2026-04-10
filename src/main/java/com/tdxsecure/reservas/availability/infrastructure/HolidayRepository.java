package io.aireservas.core.availability.infrastructure;

import io.aireservas.core.availability.domain.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface HolidayRepository extends JpaRepository<Holiday, UUID> {

    @Query("""
        SELECT h
        FROM Holiday h
        WHERE h.active = true
          AND h.holidayDate = :holidayDate
          AND (h.location IS NULL OR h.location.id = :locationId)
    """)
    List<Holiday> findActiveByDateAndLocationOrGlobal(
        @Param("holidayDate") LocalDate holidayDate,
        @Param("locationId") UUID locationId
    );
}
