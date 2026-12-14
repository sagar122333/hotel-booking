package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.request.PaymentRequest;
import com.example.hotelbooking.dto.response.PaymentResponse;
import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.Payment;
import com.example.hotelbooking.enums.BookingStatus;
import com.example.hotelbooking.enums.PaymentMethod;
import com.example.hotelbooking.model.PaymentOutcome;
import com.example.hotelbooking.repository.PaymentRepository;
import com.example.hotelbooking.strategy.payment.PaymentProcessorRegistry;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final BookingService bookingService;
    private final PaymentRepository paymentRepository;
    private final PaymentProcessorRegistry processors;
    private final Clock clock;

    @Transactional
    public PaymentResponse pay(Long bookingId, PaymentRequest request, String idempotencyKey) {
        Booking booking = bookingService.lockBooking(bookingId);
        Payment payment = replayOf(booking, idempotencyKey)
                .orElseGet(() -> charge(booking, request.method(), idempotencyKey));
        return PaymentResponse.from(payment);
    }

    private Optional<Payment> replayOf(Booking booking, String idempotencyKey) {
        return Optional.ofNullable(idempotencyKey)
                .flatMap(key -> paymentRepository.findByBookingIdAndIdempotencyKey(booking.getId(), key));
    }

    private Payment charge(Booking booking, PaymentMethod method, String idempotencyKey) {
        booking.requireTransitionTo(BookingStatus.CONFIRMED);
        PaymentOutcome outcome = processors.get(method).charge(booking.getTotalAmount(), "BOOKING-" + booking.getId());
        Payment payment = paymentRepository.save(new Payment(
                booking, method, booking.getTotalAmount(), outcome, idempotencyKey, LocalDateTime.now(clock)));
        applyOutcome(booking, outcome);
        return payment;
    }

    private void applyOutcome(Booking booking, PaymentOutcome outcome) {
        if (outcome.successful()) {
            booking.confirm();
        } else {
            booking.markPaymentFailed();
        }
    }
}
