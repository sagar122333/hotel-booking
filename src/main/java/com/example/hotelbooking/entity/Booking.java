package com.example.hotelbooking.entity;

import com.example.hotelbooking.enums.BookingStatus;
import com.example.hotelbooking.exception.InvalidStateTransitionException;
import com.example.hotelbooking.model.StayPeriod;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bookings", indexes = {
        @Index(name = "idx_booking_inventory", columnList = "room_type_id, check_in, check_out"),
        @Index(name = "idx_booking_status_created", columnList = "status, created_at")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_type_id")
    private RoomType roomType;

    @Column(nullable = false)
    private String guestName;

    @Column(nullable = false)
    private String guestEmail;

    @Column(name = "check_in", nullable = false)
    private LocalDate checkIn;

    @Column(name = "check_out", nullable = false)
    private LocalDate checkOut;

    @Column(nullable = false)
    private int guests;

    @Column(nullable = false)
    private int rooms;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal refundAmount = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Booking(RoomType roomType,
                   String guestName,
                   String guestEmail,
                   StayPeriod stay,
                   int guests,
                   int rooms,
                   BigDecimal totalAmount,
                   LocalDateTime createdAt) {
        this.roomType = roomType;
        this.guestName = guestName;
        this.guestEmail = guestEmail;
        this.checkIn = stay.checkIn();
        this.checkOut = stay.checkOut();
        this.guests = guests;
        this.rooms = rooms;
        this.totalAmount = totalAmount;
        this.createdAt = createdAt;
        this.status = BookingStatus.PENDING_PAYMENT;
    }

    public boolean staysOn(LocalDate night) {
        return !night.isBefore(checkIn) && night.isBefore(checkOut);
    }

    public void requireTransitionTo(BookingStatus next) {
        if (!status.canTransitionTo(next)) {
            throw new InvalidStateTransitionException("Booking %d cannot move from %s to %s".formatted(id, status, next));
        }
    }

    public void confirm() {
        transitionTo(BookingStatus.CONFIRMED);
    }

    public void markPaymentFailed() {
        transitionTo(BookingStatus.PAYMENT_FAILED);
    }

    public void expire() {
        transitionTo(BookingStatus.EXPIRED);
    }

    public void cancel(BigDecimal refundAmount) {
        transitionTo(BookingStatus.CANCELLED);
        this.refundAmount = refundAmount;
    }

    private void transitionTo(BookingStatus next) {
        requireTransitionTo(next);
        this.status = next;
    }
}
