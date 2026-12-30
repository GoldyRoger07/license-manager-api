package com.raikiservices.licensemanager.common.mail;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@ConditionalOnProperty(name = "app.mail.mode", havingValue = "console", matchIfMissing = true)
public class ConsoleEmailService implements EmailService {

    @Override
    public void sendHtmlEmail(String to, String subject, String title, String bodyHtml) {
        log.info("""
                
                ================ [EMAIL SIMULÉ - MODE CONSOLE] ================
                À       : {}
                Sujet   : {}
                Titre   : {}
                Contenu : {}
                ===============================================================
                """, to, subject, title, bodyHtml.replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ").trim());
    }

    @Override
    public void sendOtpCode(String to, String code, String purpose) {
        log.info("""
                
                ================ [CODE OTP - MODE CONSOLE] ====================
                À       : {}
                Action  : {}
                CODE    : >>> {} <<<
                ===============================================================
                """, to, purpose, code);
    }

    @Override
    public void sendSubscriptionActivated(String to, String companyName, String productName, String licenseKey, String validUntilFormatted) {
        log.info("""
                
                ================ [LICENCE ACTIVÉE - MODE CONSOLE] =============
                À          : {} ({})
                Logiciel   : {}
                Clé        : {}
                Valide     : {}
                ===============================================================
                """, to, companyName, productName, licenseKey, validUntilFormatted);
    }

    @Override
    public void sendExpirationWarning(String to, String companyName, String productName, long daysRemaining, String expirationDateFormatted) {
        log.info("""
                
                ================ [ALERTE EXPIRATION - MODE CONSOLE] ===========
                À          : {} ({})
                Logiciel   : {}
                Expire le  : {} (dans {} jour(s))
                ===============================================================
                """, to, companyName, productName, expirationDateFormatted, daysRemaining);
    }
}
