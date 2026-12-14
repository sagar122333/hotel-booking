package com.example.hotelbooking.dto.response;

import com.example.hotelbooking.entity.RoomType;
import java.math.BigDecimal;

public record AvailableRoomResponse(Long roomTypeId,
                                    String name,
                                    int maxGuests,
                                    int availableRooms,
                                    int roomsRequired,
                                    BigDecimal totalPrice) {

    public static AvailableRoomResponse of(RoomType roomType, int availableRooms, int roomsRequired, BigDecimal totalPrice) {
        return new AvailableRoomResponse(
                roomType.getId(),
                roomType.getName(),
                roomType.getMaxGuests(),
                availableRooms,
                roomsRequired,
                totalPrice);
    }
}
