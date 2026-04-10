package io.aireservas.core.identity.infrastructure;

import io.aireservas.core.identity.domain.Role;
import io.aireservas.core.identity.domain.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
