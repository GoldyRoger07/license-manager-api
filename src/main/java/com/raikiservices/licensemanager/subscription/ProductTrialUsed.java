package com.raikiservices.licensemanager.subscription;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "product_trials_used")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class ProductTrialUsed {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "machine_fingerprint", length = 128)
    private String machineFingerprint;
}
