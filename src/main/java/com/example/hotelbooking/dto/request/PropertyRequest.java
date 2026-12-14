package com.example.hotelbooking.dto.request;

import com.example.hotelbooking.entity.Property;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Set;

public record PropertyRequest(@NotBlank String name,
                              @NotBlank String city,
                              @NotBlank String locality,
                              @Min(1) @Max(5) int starRating,
                              Set<@NotBlank String> amenities,
                              @NotEmpty List<@Valid @NotNull RoomTypeRequest> roomTypes) {

    public Property toEntity() {
        Property property = new Property(name, city, locality, starRating, amenities == null ? Set.of() : amenities);
        roomTypes.stream().map(RoomTypeRequest::toEntity).forEach(property::addRoomType);
        return property;
    }
}
