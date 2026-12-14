package com.example.hotelbooking.model;

public record PaymentOutcome(boolean successful, String transactionId, String failureReason) {

    public static PaymentOutcome success(String transactionId) {
        return new PaymentOutcome(true, transactionId, null);
    }

    public static PaymentOutcome failure(String reason) {
        return new PaymentOutcome(false, null, reason);
    }
}
