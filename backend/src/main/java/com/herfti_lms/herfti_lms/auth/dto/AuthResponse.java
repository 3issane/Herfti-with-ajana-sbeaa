package com.herfti_lms.herfti_lms.auth.dto;

public record AuthResponse(String token, Long id, String firstname, String lastname, String email, String role) {}
