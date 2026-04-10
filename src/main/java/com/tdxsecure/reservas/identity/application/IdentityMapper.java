package io.aireservas.core.identity.application;

import io.aireservas.core.identity.api.dto.UserSummaryResponse;
import io.aireservas.core.identity.domain.AppUser;

public final class IdentityMapper {

    private IdentityMapper() {
    }

    public static UserSummaryResponse toUserSummary(AppUser user) {
        return new UserSummaryResponse(
            user.getId(),
            user.getEmail(),
            user.getFullName(),
            user.getRoles().stream().map(role -> role.getName().name()).sorted().toList()
        );
    }
}
