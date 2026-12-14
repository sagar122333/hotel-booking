package com.example.hotelbooking.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateBookingRequest(@NotNull Long propertyId,
                                   @NotNull Long roomTypeId,
                                   @NotBlank String guestName,
                                   @NotBlank @Email String guestEmail,
                                   @NotNull LocalDate checkIn,
                                   @NotNull LocalDate checkOut,
                                   @Min(1) int guests,
                                   @Min(1) Integer rooms) {

    public CreateBookingRequest {
        rooms = rooms == null ? 1 : rooms;
    }
}
