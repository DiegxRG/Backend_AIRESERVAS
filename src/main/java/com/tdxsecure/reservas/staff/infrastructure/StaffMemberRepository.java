package io.aireservas.core.staff.infrastructure;

import io.aireservas.core.staff.domain.StaffMember;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

import java.util.UUID;

public interface StaffMemberRepository extends JpaRepository<StaffMember, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM StaffMember s WHERE s.id = :id")
    Optional<StaffMember> findByIdForUpdate(@Param("id") UUID id);
}
