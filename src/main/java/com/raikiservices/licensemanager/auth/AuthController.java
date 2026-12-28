package com.raikiservices.licensemanager.auth;

import com.raikiservices.licensemanager.security.JwtService;

import org.springframework.http.ResponseEntity;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request) {

        Authentication authentication =
                authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                        request.email().trim().toLowerCase(),
                        request.password()
                    )
                );

        String email = authentication.getName();

        List<String> roles = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        String token = jwtService.generateToken(email, roles);

        return ResponseEntity.ok(
                new LoginResponse(
                    token,
                    "Bearer",
                    jwtService.getExpirationMs(),
                    email,
                    roles
                )
        );
    }

    // @GetMapping("/me")
    // public ResponseEntity<LoginResponse> me(
    //         @org.springframework.security.core.annotation.AuthenticationPrincipal
    //         org.springframework.security.core.userdetails.UserDetails user) {

    //     List<String> roles = user.getAuthorities()
    //             .stream()
    //             .map(GrantedAuthority::getAuthority)
    //             .toList();

    //     return ResponseEntity.ok(
    //             new LoginResponse(
    //                     null,
    //                     "Bearer",
    //                     0,
    //                     user.getUsername(),
    //                     roles
    //             )
    //     );
    // }

    @GetMapping("/me")
    public ResponseEntity<LoginResponse> me(
            Authentication authentication) {

        List<String> roles = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return ResponseEntity.ok(
                new LoginResponse(
                    null,
                    "Bearer",
                    0,
                    authentication.getName(),
                    roles
                )
        );
    }


}