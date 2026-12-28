package com.raikiservices.licensemanager.auth;


public record LoginRequest(
        String email,
        String password
) {}
