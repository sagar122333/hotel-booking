package com.example.hotelbooking.strategy.pricing;

import com.example.hotelbooking.entity.RoomType;
import com.example.hotelbooking.model.StayPeriod;
import java.math.BigDecimal;
import java.time.LocalDate;

public interface PricingStrategy {

    BigDecimal nightlyRate(RoomType roomType, LocalDate night);

    default BigDecimal totalFor(RoomType roomType, StayPeriod stay, int rooms) {
        return stay.nights()
                .map(night -> nightlyRate(roomType, night))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .multiply(BigDecimal.valueOf(rooms));
    }
}
