package com.abig.Cartify.service;

import com.abig.Cartify.dto.auth.AuthResponse;
import com.abig.Cartify.dto.auth.LoginRequest;
import com.abig.Cartify.dto.auth.RefreshTokenRequest;
import com.abig.Cartify.dto.auth.RegisterRequest;
import com.abig.Cartify.model.RefreshToken;
import com.abig.Cartify.model.Role;
import com.abig.Cartify.model.User;
import com.abig.Cartify.repository.UserRepository;
import com.abig.Cartify.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final AuthenticationManager authenticationManager;


    @Autowired
    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenService refreshTokenService,
            AuthenticationManager authenticationManager
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email is already registered: " + request.email());
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.ROLE_USER);

        User savedUser = userRepository.save(user);
        String accessToken = jwtService.generateAccessToken(savedUser);
        RefreshToken refreshToken = refreshTokenService.createOrRotateRefreshToken(savedUser);

        return new AuthResponse(
                accessToken,
                refreshToken.getToken(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole().name()
        );
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        String accessToken = jwtService.generateAccessToken(user);
        RefreshToken refreshToken = refreshTokenService.createOrRotateRefreshToken(user);

        return new AuthResponse(
                accessToken,
                refreshToken.getToken(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken existingToken = refreshTokenService.verifyAndGet(request.refreshToken());
        User user = existingToken.getUser();

        String newAccessToken = jwtService.generateAccessToken(user);
        RefreshToken rotatedRefreshToken = refreshTokenService.createOrRotateRefreshToken(user);

        return new AuthResponse(
                newAccessToken,
                rotatedRefreshToken.getToken(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }

    public void logout(RefreshTokenRequest request) {
        refreshTokenService.revokeByToken(request.refreshToken());
    }
}
