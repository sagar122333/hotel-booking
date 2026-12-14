package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.response.BookingResponse;
import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.Payment;
import com.example.hotelbooking.enums.BookingStatus;
import com.example.hotelbooking.enums.PaymentStatus;
import com.example.hotelbooking.exception.InvalidStateTransitionException;
import com.example.hotelbooking.repository.PaymentRepository;
import com.example.hotelbooking.strategy.cancellation.CancellationPolicy;
import com.example.hotelbooking.strategy.payment.PaymentProcessorRegistry;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CancellationService {

    private final BookingService bookingService;
    private final PaymentRepository paymentRepository;
    private final PaymentProcessorRegistry processors;
    private final CancellationPolicy cancellationPolicy;
    private final Clock clock;

    @Transactional
    public BookingResponse cancel(Long bookingId) {
        Booking booking = bookingService.lockBooking(bookingId);
        LocalDate today = LocalDate.now(clock);
        booking.requireTransitionTo(BookingStatus.CANCELLED);
        requireStayNotOver(booking, today);

        BigDecimal refund = settleRefund(booking, today);
        booking.cancel(refund);
        return BookingResponse.from(booking);
    }

    private void requireStayNotOver(Booking booking, LocalDate today) {
        if (!today.isBefore(booking.getCheckOut())) {
            throw new InvalidStateTransitionException("Booking %d is already completed".formatted(booking.getId()));
        }
    }

    private BigDecimal settleRefund(Booking booking, LocalDate today) {
        return paymentRepository.findFirstByBookingIdAndStatus(booking.getId(), PaymentStatus.SUCCESS)
                .map(payment -> refund(payment, booking, today))
                .orElse(BigDecimal.ZERO);
    }

    private BigDecimal refund(Payment payment, Booking booking, LocalDate today) {
        BigDecimal amount = cancellationPolicy.refundAmount(booking, today);
        if (amount.signum() > 0) {
            String refundTransactionId = processors.get(payment.getMethod()).refund(payment.getTransactionId(), amount);
            payment.refund(amount, refundTransactionId);
        }
        return amount;
    }
}
