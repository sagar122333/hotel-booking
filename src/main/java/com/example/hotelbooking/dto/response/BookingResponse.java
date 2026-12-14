package com.example.hotelbooking.dto.response;

import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.Property;
import com.example.hotelbooking.entity.RoomType;
import com.example.hotelbooking.enums.BookingStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BookingResponse(Long id,
                              Long propertyId,
                              String propertyName,
                              Long roomTypeId,
                              String roomTypeName,
                              String guestName,
                              String guestEmail,
                              LocalDate checkIn,
                              LocalDate checkOut,
                              int guests,
                              int rooms,
                              BookingStatus status,
                              BigDecimal totalAmount,
                              BigDecimal refundAmount,
                              LocalDateTime createdAt) {

    public static BookingResponse from(Booking booking) {
        RoomType roomType = booking.getRoomType();
        Property property = roomType.getProperty();
        return new BookingResponse(
                booking.getId(),
                property.getId(),
                property.getName(),
                roomType.getId(),
                roomType.getName(),
                booking.getGuestName(),
                booking.getGuestEmail(),
                booking.getCheckIn(),
                booking.getCheckOut(),
                booking.getGuests(),
                booking.getRooms(),
                booking.getStatus(),
                booking.getTotalAmount(),
                booking.getRefundAmount(),
                booking.getCreatedAt());
    }
}
