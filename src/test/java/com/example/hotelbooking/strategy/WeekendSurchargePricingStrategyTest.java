package com.example.hotelbooking.strategy;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.hotelbooking.entity.RoomType;
import com.example.hotelbooking.model.StayPeriod;
import com.example.hotelbooking.strategy.pricing.WeekendSurchargePricingStrategy;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class WeekendSurchargePricingStrategyTest {

    private final WeekendSurchargePricingStrategy strategy = new WeekendSurchargePricingStrategy(20);
    private final RoomType roomType = new RoomType("Deluxe", 2, 5, new BigDecimal("1000"));

    @Test
    void fridayAndSaturdayNightsCarryTheSurcharge() {
        StayPeriod thursdayToMonday = new StayPeriod(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 14));

        assertThat(strategy.totalFor(roomType, thursdayToMonday, 1)).isEqualByComparingTo("4400");
    }

    @Test
    void totalScalesWithNumberOfRooms() {
        StayPeriod mondayToWednesday = new StayPeriod(LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 16));

        assertThat(strategy.totalFor(roomType, mondayToWednesday, 3)).isEqualByComparingTo("6000");
    }
}
