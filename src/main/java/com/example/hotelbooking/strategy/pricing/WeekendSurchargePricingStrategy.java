package com.example.hotelbooking.strategy.pricing;

import com.example.hotelbooking.entity.RoomType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "hotel.pricing.strategy", havingValue = "weekend")
public class WeekendSurchargePricingStrategy implements PricingStrategy {

    private static final Set<DayOfWeek> SURCHARGE_DAYS = Set.of(DayOfWeek.FRIDAY, DayOfWeek.SATURDAY);
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final BigDecimal multiplier;

    public WeekendSurchargePricingStrategy(@Value("${hotel.pricing.weekend-surcharge-percent:20}") int surchargePercent) {
        this.multiplier = BigDecimal.ONE.add(BigDecimal.valueOf(surchargePercent).divide(HUNDRED));
    }

    @Override
    public BigDecimal nightlyRate(RoomType roomType, LocalDate night) {
        BigDecimal base = roomType.getBasePrice();
        return SURCHARGE_DAYS.contains(night.getDayOfWeek())
                ? base.multiply(multiplier).setScale(2, RoundingMode.HALF_UP)
                : base;
    }
}
