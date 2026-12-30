package com.raikiservices.licensemanager.common.crypto;

import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

@Service
public class LicenseCryptoService {

    private final SecretKeySpec masterAesKey;

    public LicenseCryptoService(@Value("${app.master-encryption-key}") String masterKeyBase64) {
        byte[] keyBytes = Base64.getDecoder().decode(masterKeyBase64);
        this.masterAesKey = new SecretKeySpec(keyBytes, "AES");
    }

    public GeneratedKeys generateProductKeys() {
        try {
            KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
            kpg.initialize(2048);
            KeyPair kp = kpg.generateKeyPair();

            String publicPem = "-----BEGIN PUBLIC KEY-----\n" +
                    Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(kp.getPublic().getEncoded()) +
                    "\n-----END PUBLIC KEY-----";

            String encryptedPrivate = encryptPrivateKey(kp.getPrivate().getEncoded());
            return new GeneratedKeys(publicPem, encryptedPrivate);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération des clés RSA", e);
        }
    }

    public String signOfflineLicense(
            String encryptedPrivateKey,
            String productCode,
            String licenseKey,
            String machineFingerprint,
            String companyName,
            Instant validUntil,
            String featuresJson
    ) {
        PrivateKey privateKey = decryptPrivateKey(encryptedPrivateKey);

        return Jwts.builder()
                .subject(licenseKey)
                .issuer("raikiservices-licensemanager")
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(validUntil))
                .claims(Map.of(
                        "prod", productCode,
                        "hwid", machineFingerprint,
                        "org", companyName != null ? companyName : "",
                        "feat", featuresJson != null ? featuresJson : "{}"
                ))
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }

    private String encryptPrivateKey(byte[] privateKeyBytes) throws Exception {
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, masterAesKey);
        return Base64.getEncoder().encodeToString(cipher.doFinal(privateKeyBytes));
    }

    private PrivateKey decryptPrivateKey(String encryptedBase64) {
        try {
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, masterAesKey);
            byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(encryptedBase64));
            return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(decrypted));
        } catch (Exception e) {
            throw new RuntimeException("Impossible de déchiffrer la clé privée du produit", e);
        }
    }

    public record GeneratedKeys(String publicKeyPem, String encryptedPrivateKey) {}
}
