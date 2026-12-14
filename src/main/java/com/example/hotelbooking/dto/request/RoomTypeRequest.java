package com.example.hotelbooking.dto.request;

import com.example.hotelbooking.entity.RoomType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record RoomTypeRequest(@NotBlank String name,
                              @Positive int maxGuests,
                              @Positive int totalRooms,
                              @NotNull @Positive BigDecimal basePrice) {

    public RoomType toEntity() {
        return new RoomType(name, maxGuests, totalRooms, basePrice);
    }
}
