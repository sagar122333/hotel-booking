package com.example.hotelbooking.enums;

import java.util.EnumSet;
import java.util.Set;

public enum BookingStatus {
    PENDING_PAYMENT,
    PAYMENT_FAILED,
    CONFIRMED,
    CANCELLED,
    EXPIRED;

    public Set<BookingStatus> allowedTransitions() {
        return switch (this) {
            case PENDING_PAYMENT -> EnumSet.of(PAYMENT_FAILED, CONFIRMED, CANCELLED, EXPIRED);
            case PAYMENT_FAILED -> EnumSet.of(CONFIRMED, CANCELLED, EXPIRED);
            case CONFIRMED -> EnumSet.of(CANCELLED);
            case CANCELLED, EXPIRED -> EnumSet.noneOf(BookingStatus.class);
        };
    }

    public boolean canTransitionTo(BookingStatus next) {
        return allowedTransitions().contains(next);
    }

    public static Set<BookingStatus> inventoryHolding() {
        return EnumSet.of(PENDING_PAYMENT, PAYMENT_FAILED, CONFIRMED);
    }

    public static Set<BookingStatus> awaitingPayment() {
        return EnumSet.of(PENDING_PAYMENT, PAYMENT_FAILED);
    }
}
