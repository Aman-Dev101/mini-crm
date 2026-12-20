package com.aman.minicrm.service;

import com.aman.minicrm.dto.LoginRequest;
import com.aman.minicrm.dto.LoginResponse;
import com.aman.minicrm.dto.UserSummary;
import com.aman.minicrm.entity.User;
import com.aman.minicrm.exception.ResourceNotFoundException;
import com.aman.minicrm.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokens;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, TokenService tokens) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokens = tokens;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = users.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(AuthService::invalidCredentials);
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw invalidCredentials();
        }
        TokenService.IssuedToken token = tokens.issue(user);
        return new LoginResponse(token.value(), "Bearer", token.expiresAt(), UserSummary.from(user));
    }

    @Transactional(readOnly = true)
    public UserSummary currentUser(Long userId) {
        return users.findById(userId)
                .map(UserSummary::from)
                .orElseThrow(() -> new ResourceNotFoundException("User " + userId + " not found"));
    }

    // The same message for an unknown email and a wrong password, so attackers can't tell which emails exist.
    private static ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
    }
}