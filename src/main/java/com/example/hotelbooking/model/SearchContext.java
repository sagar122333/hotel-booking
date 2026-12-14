package com.example.hotelbooking.model;

import com.example.hotelbooking.dto.request.PropertySearchRequest;
import com.example.hotelbooking.entity.RoomType;

import java.util.Map;

public record SearchContext(PropertySearchRequest request,
                            StayPeriod stay,
                            Map<Long, Integer> availableRooms) {

    public int availableRoomsOf(RoomType roomType) {
        return availableRooms.getOrDefault(roomType.getId(), 0);
    }
}
