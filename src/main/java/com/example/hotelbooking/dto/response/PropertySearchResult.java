package com.example.hotelbooking.dto.response;

import com.example.hotelbooking.entity.Property;
import java.util.List;
import java.util.Set;

public record PropertySearchResult(Long propertyId,
                                   String name,
                                   String city,
                                   String locality,
                                   int starRating,
                                   Set<String> amenities,
                                   List<AvailableRoomResponse> availableRooms) {

    public static PropertySearchResult of(Property property, List<AvailableRoomResponse> availableRooms) {
        return new PropertySearchResult(
                property.getId(),
                property.getName(),
                property.getCity(),
                property.getLocality(),
                property.getStarRating(),
                Set.copyOf(property.getAmenities()),
                availableRooms);
    }
}
