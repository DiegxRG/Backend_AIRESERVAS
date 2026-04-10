package io.aireservas.core.identity.application;

import io.aireservas.core.identity.api.dto.AuthResponse;
import io.aireservas.core.identity.api.dto.LoginRequest;
import io.aireservas.core.identity.api.dto.RegisterRequest;
import io.aireservas.core.identity.domain.AppUser;
import io.aireservas.core.identity.domain.Role;
import io.aireservas.core.identity.domain.RoleName;
import io.aireservas.core.identity.infrastructure.AppUserRepository;
import io.aireservas.core.identity.infrastructure.RoleRepository;
import io.aireservas.core.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
        AppUserRepository appUserRepository,
        RoleRepository roleRepository,
        PasswordEncoder passwordEncoder,
        AuthenticationManager authenticationManager,
        JwtService jwtService
    ) {
        this.appUserRepository = appUserRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());

        if (appUserRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("El correo ya esta registrado");
        }

        Role defaultRole = roleRepository.findByName(RoleName.CLIENTE)
            .orElseThrow(() -> new IllegalStateException("No existe el rol CLIENTE"));

        AppUser user = new AppUser();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.getRoles().add(defaultRole);

        AppUser savedUser = appUserRepository.save(user);
        String token = jwtService.generateToken(savedUser);

        return new AuthResponse(
            token,
            "Bearer",
            jwtService.getExpirationSeconds(),
            IdentityMapper.toUserSummary(savedUser)
        );
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());

        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password())
            );
        } catch (BadCredentialsException ex) {
            throw new BadCredentialsException("Credenciales invalidas");
        }

        AppUser user = appUserRepository.findByEmail(email)
            .orElseThrow(() -> new BadCredentialsException("Credenciales invalidas"));

        String token = jwtService.generateToken(user);

        return new AuthResponse(
            token,
            "Bearer",
            jwtService.getExpirationSeconds(),
            IdentityMapper.toUserSummary(user)
        );
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
