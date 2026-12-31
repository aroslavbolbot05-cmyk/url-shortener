package com.example.urlshortener.auth;

import com.example.urlshortener.common.ApiException;
import com.example.urlshortener.security.JwtTokenService;
import com.example.urlshortener.user.User;
import com.example.urlshortener.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registration and authentication of users.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService tokenService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Transactional
    public TokenResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ApiException(HttpStatus.CONFLICT, "Username is already taken");
        }
        String passwordHash = passwordEncoder.encode(request.password());
        userRepository.save(new User(request.username(), passwordHash));
        return createToken(request.username());
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .filter(found -> passwordEncoder.matches(
                        request.password(), found.getPasswordHash()))
                .orElseThrow(() -> new ApiException(
                        HttpStatus.UNAUTHORIZED, "Invalid username or password"));
        return createToken(user.getUsername());
    }

    private TokenResponse createToken(String username) {
        return new TokenResponse(
                tokenService.createToken(username),
                "Bearer",
                tokenService.getTokenLifetime().toSeconds());
    }
}
