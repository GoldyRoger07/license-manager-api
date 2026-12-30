package com.raikiservices.licensemanager.common.mail;

public interface EmailService {

    void sendHtmlEmail(String to, String subject, String title, String bodyHtml);

    void sendOtpCode(String to, String code, String purpose);

    void sendSubscriptionActivated(String to, String companyName, String productName, String licenseKey, String validUntilFormatted);

    void sendExpirationWarning(String to, String companyName, String productName, long daysRemaining, String expirationDateFormatted);
}
