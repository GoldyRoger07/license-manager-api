package com.raikiservices.licensemanager.admin;

import com.raikiservices.licensemanager.admin.AdminUser;
import com.raikiservices.licensemanager.admin.AdminUserRepository;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final AdminUserRepository adminUserRepository;

    public CustomUserDetailsService(
            AdminUserRepository adminUserRepository) {
        this.adminUserRepository = adminUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        AdminUser admin = adminUserRepository
                .findByEmailWithRoles(email.trim().toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Administrateur introuvable."
                ));

        var authorities = admin.getRoles()
                .stream()
                .map(role -> new SimpleGrantedAuthority(
                        "ROLE_" + role.getName().name()
                ))
                .collect(Collectors.toSet());

        return User.builder()
                .username(admin.getEmail())
                .password(admin.getPasswordHash())
                .authorities(authorities)
                .disabled(!admin.isEnabled())
                .build();
    }
}