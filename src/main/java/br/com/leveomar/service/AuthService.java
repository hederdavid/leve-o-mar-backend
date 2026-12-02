package br.com.leveomar.service;

import br.com.leveomar.config.JwtService;
import br.com.leveomar.domain.User;
import br.com.leveomar.domain.UserBadge;
import br.com.leveomar.domain.UserRole;
import br.com.leveomar.dto.AuthDtos.*;
import br.com.leveomar.exception.ConflictException;
import br.com.leveomar.repository.UserBadgeRepository;
import br.com.leveomar.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final UserBadgeRepository badgeRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;

    public AuthService(
            UserRepository userRepository,
            UserBadgeRepository badgeRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            UserService userService
    ) {
        this.userRepository = userRepository;
        this.badgeRepository = badgeRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userService = userService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String normalizedEmail = req.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("Já existe uma conta cadastrada com este e-mail.");
        }

        User user = new User();
        user.setName(req.name().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setPhone(req.phone() != null ? req.phone().trim() : null);
        user.setCpf(req.cpf() != null ? req.cpf().trim() : null);
        user.setRole(UserRole.CUSTOMER);
        user = userRepository.save(user);

        UserBadge welcomeBadge = new UserBadge();
        welcomeBadge.setUser(user);
        welcomeBadge.setCode("FIRST_BOARDING");
        welcomeBadge.setTitle("Primeiro Embarque");
        welcomeBadge.setDescription("Bem-vindo ao porto de memórias do Leve o Mar.");
        welcomeBadge.setCategory("TIME_COLLECTOR");
        welcomeBadge.setUnlockedAt(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        badgeRepository.save(welcomeBadge);

        String token = jwtService.generateToken(user);
        return new AuthResponse(token, userService.buildUserResponse(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        String normalizedEmail = req.email().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, req.password())
        );

        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow();
        String token = jwtService.generateToken(user);
        return new AuthResponse(token, userService.buildUserResponse(user));
    }
}
