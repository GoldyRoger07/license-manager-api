package com.raikiservices.licensemanager.payment.dto;

public record ReviewPaymentRequest(
        boolean approved,
        String adminNotes
) {}
