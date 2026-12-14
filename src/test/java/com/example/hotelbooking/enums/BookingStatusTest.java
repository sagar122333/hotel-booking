package com.example.hotelbooking.enums;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BookingStatusTest {

    @ParameterizedTest
    @CsvSource({
            "PENDING_PAYMENT,CONFIRMED,true",
            "PENDING_PAYMENT,PAYMENT_FAILED,true",
            "PENDING_PAYMENT,EXPIRED,true",
            "PAYMENT_FAILED,CONFIRMED,true",
            "CONFIRMED,CANCELLED,true",
            "CONFIRMED,EXPIRED,false",
            "CONFIRMED,PENDING_PAYMENT,false",
            "CANCELLED,CONFIRMED,false",
            "EXPIRED,CONFIRMED,false"
    })
    void transitionsFollowTheLifecycle(BookingStatus from, BookingStatus to, boolean allowed) {
        assertThat(from.canTransitionTo(to)).isEqualTo(allowed);
    }

    @ParameterizedTest
    @CsvSource({"PENDING_PAYMENT,true", "PAYMENT_FAILED,true", "CONFIRMED,true", "CANCELLED,false", "EXPIRED,false"})
    void onlyLiveBookingsHoldInventory(BookingStatus status, boolean holds) {
        assertThat(BookingStatus.inventoryHolding().contains(status)).isEqualTo(holds);
    }
}
