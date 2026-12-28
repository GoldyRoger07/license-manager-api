package com.raikiservices.licensemanager.config;

import org.springframework.security.crypto.password.PasswordEncoder;
import com.raikiservices.licensemanager.admin.AdminUser;
import com.raikiservices.licensemanager.admin.AdminUserRepository;
import com.raikiservices.licensemanager.role.Role;
import com.raikiservices.licensemanager.role.RoleName;
import com.raikiservices.licensemanager.role.RoleRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.HashSet;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final AdminUserRepository adminUserRepository;

    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap.admin.email:}")
    private String adminEmail;

    @Value("${app.bootstrap.admin.password:}")
    private String adminPassword;

    @Value("${app.bootstrap.admin.first-name:Administrateur}")
    private String firstName;

    @Value("${app.bootstrap.admin.last-name:Principal}")
    private String lastName;

    public DataInitializer(
            RoleRepository roleRepository,
            AdminUserRepository adminUserRepository,
            PasswordEncoder passwordEncoder) {

        this.roleRepository = roleRepository;
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        initializeRoles();
        initializeSuperAdmin();
    }

    private void initializeRoles() {

        for (RoleName roleName : RoleName.values()) {

            if (roleRepository.findByName(roleName).isEmpty()) {

                roleRepository.save(new Role(roleName));

                System.out.println("Rôle créé : " + roleName);
            }
        }
    }

    private void initializeSuperAdmin() {

        // Si aucune configuration n'est fournie, ne pas créer de compte.
        if (adminEmail.isBlank() && adminPassword.isBlank()) {
            System.out.println("Initialisation du SUPER_ADMIN ignorée.");
            return;
        }

        // Refuser une configuration incomplète.
        if (adminEmail.isBlank() || adminPassword.isBlank()) {
            throw new IllegalStateException(
                "L'email et le mot de passe du SUPER_ADMIN sont obligatoires."
            );
        }

        String normalizedEmail = adminEmail.trim().toLowerCase();

        if (adminUserRepository.existsByEmail(normalizedEmail)) {
            System.out.println("Le SUPER_ADMIN existe déjà.");
            return;
        }

        Role superAdminRole = roleRepository
                .findByName(RoleName.SUPER_ADMIN)
                .orElseThrow();

        // BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        AdminUser admin = new AdminUser();

        admin.setFirstName(firstName);
        admin.setLastName(lastName);
        admin.setEmail(normalizedEmail);
        // admin.setPasswordHash(encoder.encode(adminPassword));
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setEnabled(true);

        admin.setRoles(new HashSet<>());
        admin.getRoles().add(superAdminRole);

        adminUserRepository.save(admin);

        System.out.println("Premier SUPER_ADMIN créé avec succès.");
    }
}
