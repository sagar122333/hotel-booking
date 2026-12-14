package com.example.hotelbooking.dto.response;

import com.example.hotelbooking.entity.Payment;
import com.example.hotelbooking.enums.BookingStatus;
import com.example.hotelbooking.enums.PaymentMethod;
import com.example.hotelbooking.enums.PaymentStatus;
import java.math.BigDecimal;

public record PaymentResponse(Long id,
                              Long bookingId,
                              PaymentMethod method,
                              BigDecimal amount,
                              PaymentStatus status,
                              String transactionId,
                              String failureReason,
                              BookingStatus bookingStatus) {

    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getBooking().getId(),
                payment.getMethod(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getTransactionId(),
                payment.getFailureReason(),
                payment.getBooking().getStatus());
    }
}
