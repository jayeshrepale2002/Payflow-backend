package com.payflow.user.service;

import com.payflow.user.dto.AuthDtos.AuthResponse;
import com.payflow.user.dto.AuthDtos.LoginRequest;
import com.payflow.user.dto.AuthDtos.RegisterRequest;
import com.payflow.user.dto.AuthDtos.UserDto;
import com.payflow.user.entity.Role;
import com.payflow.user.entity.User;
import com.payflow.user.exception.EmailAlreadyExistsException;
import com.payflow.user.exception.InvalidCredentialsException;
import com.payflow.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = normalize(req.email());
        if (users.existsByEmail(email)) {
            throw new EmailAlreadyExistsException();
        }
        User saved = users.save(new User(req.name().trim(), email, encoder.encode(req.password()), Role.USER));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        User user = users.findByEmail(normalize(req.email()))
                .filter(u -> encoder.matches(req.password(), u.getPasswordHash()))
                .orElseThrow(InvalidCredentialsException::new);
        return toResponse(user);
    }

    private AuthResponse toResponse(User user) {
        return new AuthResponse(jwt.generateToken(user), UserDto.from(user));
    }

    private String normalize(String email) {
        return email.trim().toLowerCase();
    }
}