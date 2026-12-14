package com.example.hotelbooking.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import org.springframework.format.annotation.DateTimeFormat;

public record PropertySearchRequest(@NotBlank String city,
                                    String locality,
                                    @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
                                    @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
                                    @Min(1) Integer guests,
                                    @PositiveOrZero BigDecimal minPrice,
                                    @PositiveOrZero BigDecimal maxPrice,
                                    @Min(1) @Max(5) Integer minStarRating,
                                    Set<String> amenities) {

    public PropertySearchRequest {
        guests = guests == null ? 1 : guests;
        amenities = amenities == null ? Set.of() : Set.copyOf(amenities);
    }
}
