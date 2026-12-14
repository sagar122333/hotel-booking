package com.example.hotelbooking.strategy.pricing;

import com.example.hotelbooking.entity.RoomType;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "hotel.pricing.strategy", havingValue = "base", matchIfMissing = true)
public class BasePricingStrategy implements PricingStrategy {

    @Override
    public BigDecimal nightlyRate(RoomType roomType, LocalDate night) {
        return roomType.getBasePrice();
    }
}
