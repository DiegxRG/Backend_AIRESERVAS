package io.aireservas.core.identity.api;

import io.aireservas.core.identity.api.dto.UserSummaryResponse;
import io.aireservas.core.identity.application.IdentityMapper;
import io.aireservas.core.identity.domain.AppUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    @GetMapping("/me")
    public UserSummaryResponse me(@AuthenticationPrincipal AppUser user) {
        return IdentityMapper.toUserSummary(user);
    }
}
