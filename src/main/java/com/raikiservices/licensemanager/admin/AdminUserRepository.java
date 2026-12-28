package com.raikiservices.licensemanager.admin;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.Optional;

public interface AdminUserRepository
        extends JpaRepository<AdminUser, Long> {

    Optional<AdminUser> findByEmail(String email);
    
    @EntityGraph(attributePaths = "roles")
     @Query("SELECT a FROM AdminUser a WHERE a.email = :email")
    Optional<AdminUser> findByEmailWithRoles(@Param("email") String email);

    boolean existsByEmail(String email);
}