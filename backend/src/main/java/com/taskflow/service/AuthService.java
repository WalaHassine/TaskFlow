package com.taskflow.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.taskflow.dto.JwtResponse;
import com.taskflow.dto.LoginRequest;
import com.taskflow.dto.RegisterRequest;
import com.taskflow.exception.BadRequestException;
import com.taskflow.model.User;
import com.taskflow.repository.UserRepository;
import com.taskflow.security.JwtUtil;

import lombok.RequiredArgsConstructor;

@Service @RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;

    public JwtResponse register(RegisterRequest r) {
        if (users.existsByEmail(r.email())) throw new BadRequestException("Email déjà utilisé");
        if (users.existsByUsername(r.username())) throw new BadRequestException("Nom d'utilisateur déjà pris");
        User u = new User();
        u.setUsername(r.username());
        u.setEmail(r.email());
        u.setPasswordHash(encoder.encode(r.password()));
        users.save(u);
        return new JwtResponse(jwtUtil.generate(u.getEmail()), "Bearer", u.getId(), u.getUsername());
    }

    public JwtResponse login(LoginRequest r) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(r.email(), r.password()));
        User u = users.findByEmail(r.email()).orElseThrow();
        return new JwtResponse(jwtUtil.generate(u.getEmail()), "Bearer", u.getId(), u.getUsername());
    }
}