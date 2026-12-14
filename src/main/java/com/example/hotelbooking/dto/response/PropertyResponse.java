package com.example.hotelbooking.dto.response;

import com.example.hotelbooking.entity.Property;
import java.util.List;
import java.util.Set;

public record PropertyResponse(Long id,
                               Long ownerId,
                               String name,
                               String city,
                               String locality,
                               int starRating,
                               Set<String> amenities,
                               List<RoomTypeResponse> roomTypes) {

    public static PropertyResponse from(Property property) {
        return new PropertyResponse(
                property.getId(),
                property.getOwner().getId(),
                property.getName(),
                property.getCity(),
                property.getLocality(),
                property.getStarRating(),
                Set.copyOf(property.getAmenities()),
                property.getRoomTypes().stream().map(RoomTypeResponse::from).toList());
    }
}
