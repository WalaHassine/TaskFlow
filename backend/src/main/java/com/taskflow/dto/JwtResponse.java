package com.taskflow.dto;


public record JwtResponse(String token, String type, Long userId, String username) {}