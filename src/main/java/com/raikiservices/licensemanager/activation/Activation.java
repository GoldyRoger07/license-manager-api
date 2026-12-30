package com.raikiservices.licensemanager.activation;

import com.raikiservices.licensemanager.subscription.Subscription;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "activations")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Activation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subscription_id", nullable = false)
    private Subscription subscription;

    @Column(name = "machine_fingerprint", nullable = false, length = 128)
    private String machineFingerprint;

    @Column(name = "device_name", length = 150)
    private String deviceName;

    @Column(name = "last_lease_expires_at", nullable = false)
    private Instant lastLeaseExpiresAt;

    @Column(name = "last_sync_at")
    private Instant lastSyncAt;
}
