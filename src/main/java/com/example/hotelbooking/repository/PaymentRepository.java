package com.example.hotelbooking.repository;

import com.example.hotelbooking.entity.Payment;
import com.example.hotelbooking.enums.PaymentStatus;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByBookingIdAndIdempotencyKey(Long bookingId, String idempotencyKey);

    Optional<Payment> findFirstByBookingIdAndStatus(Long bookingId, PaymentStatus status);
}
