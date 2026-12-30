package com.raikiservices.licensemanager.common.mail;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.mail.mode", havingValue = "smtp")
public class SmtpEmailService implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@raikiservices.com}")
    private String fromAddress;

    @Override
    @Async
    public void sendHtmlEmail(String to, String subject, String title, String bodyHtml) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    message,
                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                    StandardCharsets.UTF_8.name()
            );

            helper.setFrom(fromAddress, "Raiki Licenses");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(wrapInAppleStyleTemplate(title, bodyHtml), true);

            mailSender.send(message);
        } catch (Exception e) {
            log.error("Échec de l'envoi d'email SMTP à {} : {}", to, e.getMessage());
        }
    }

    @Override
    @Async
    public void sendOtpCode(String to, String code, String purpose) {
        String subject = "Votre code de vérification : " + code;
        String body = """
                <p>Bonjour,</p>
                <p>Voici votre code à usage unique pour <strong>%s</strong> :</p>
                <div style="margin:24px 0;padding:16px;background:#f5f5f7;border-radius:12px;text-align:center;font-family:monospace;font-size:28px;font-weight:700;letter-spacing:6px;color:#1d1d1f;">
                    %s
                </div>
                <p style="color:#86868b;font-size:13px;">Ce code est valable pendant 10 minutes.</p>
                """.formatted(purpose, code);

        sendHtmlEmail(to, subject, "Code de sécurité", body);
    }

    @Override
    @Async
    public void sendSubscriptionActivated(String to, String companyName, String productName, String licenseKey, String validUntilFormatted) {
        String subject = "Votre licence " + productName + " est active";
        String body = """
                <p>Bonjour <strong>%s</strong>,</p>
                <p>Votre paiement a été validé. Votre abonnement pour <strong>%s</strong> est désormais actif jusqu'au <strong>%s</strong>.</p>
                <p>Clé de licence : <code style="background:#f5f5f7;padding:4px 8px;border-radius:6px;font-weight:600;">%s</code></p>
                <p style="color:#86868b;font-size:13px;">Si votre ordinateur Windows est connecté à internet, il se renouvellera automatiquement. Sinon, téléchargez votre fichier <code>license.lic</code> depuis votre espace client.</p>
                """.formatted(companyName != null ? companyName : "Client", productName, validUntilFormatted, licenseKey);

        sendHtmlEmail(to, subject, "Abonnement activé", body);
    }

    @Override
    @Async
    public void sendExpirationWarning(String to, String companyName, String productName, long daysRemaining, String expirationDateFormatted) {
        String subject = "Rappel : Votre licence " + productName + " expire dans " + daysRemaining + " jour(s)";
        String body = """
                <p>Bonjour <strong>%s</strong>,</p>
                <p>Votre licence pour le logiciel <strong>%s</strong> arrivera à expiration le <strong>%s</strong> (dans %d jour(s)).</p>
                <p>Pensez à soumettre votre renouvellement depuis votre portail client afin d'éviter toute interruption de service sur vos postes Windows.</p>
                """.formatted(companyName != null ? companyName : "Client", productName, expirationDateFormatted, daysRemaining);

        sendHtmlEmail(to, subject, "Expiration proche", body);
    }

    private String wrapInAppleStyleTemplate(String title, String contentHtml) {
        return """
                <div style="font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,sans-serif;background:#f5f5f7;padding:32px 16px;color:#1d1d1f;">
                  <div style="max-width:480px;margin:0 auto;background:#ffffff;border-radius:16px;padding:32px;border:1px solid #e5e5ea;">
                    <div style="font-size:12px;font-weight:600;color:#0071e3;text-transform:uppercase;letter-spacing:0.05em;">Raiki Licenses</div>
                    <h2 style="margin:8px 0 20px;font-size:20px;font-weight:600;">%s</h2>
                    <div style="font-size:15px;line-height:1.5;">%s</div>
                    <hr style="border:none;border-top:1px solid #e5e5ea;margin:28px 0 16px;" />
                    <div style="font-size:12px;color:#86868b;">Cet email a été envoyé automatiquement par Raiki Services.</div>
                  </div>
                </div>
                """.formatted(title, contentHtml);
    }
}
