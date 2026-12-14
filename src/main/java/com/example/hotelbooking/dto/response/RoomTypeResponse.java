package com.example.hotelbooking.dto.response;

import com.example.hotelbooking.entity.RoomType;
import java.math.BigDecimal;

public record RoomTypeResponse(Long id, String name, int maxGuests, int totalRooms, BigDecimal basePrice) {

    public static RoomTypeResponse from(RoomType roomType) {
        return new RoomTypeResponse(
                roomType.getId(),
                roomType.getName(),
                roomType.getMaxGuests(),
                roomType.getTotalRooms(),
                roomType.getBasePrice());
    }
}
