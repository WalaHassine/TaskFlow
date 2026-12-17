package com.taskflow.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.taskflow.dto.JwtResponse;
import com.taskflow.dto.LoginRequest;
import com.taskflow.dto.RegisterRequest;
import com.taskflow.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor
@Tag(name = "Authentification", description = "Inscription et connexion (JWT)")
public class AuthController {
    private final AuthService authService;

    @Operation(summary = "Créer un compte")
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public JwtResponse register(@Valid @RequestBody RegisterRequest r) { return authService.register(r); }

    @Operation(summary = "Se connecter et obtenir un JWT")
    @PostMapping("/login")
    public JwtResponse login(@Valid @RequestBody LoginRequest r) { return authService.login(r); }
}