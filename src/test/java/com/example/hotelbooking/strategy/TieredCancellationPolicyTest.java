package com.example.hotelbooking.strategy;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.hotelbooking.config.CancellationProperties;
import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.RoomType;
import com.example.hotelbooking.model.StayPeriod;
import com.example.hotelbooking.strategy.cancellation.TieredCancellationPolicy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TieredCancellationPolicyTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 10);

    private final TieredCancellationPolicy policy =
            new TieredCancellationPolicy(new CancellationProperties(7, 2, 50));

    @ParameterizedTest
    @CsvSource({"30,1000.00", "7,1000.00", "6,500.00", "2,500.00", "1,0.00", "0,0.00"})
    void refundDependsOnDaysLeftBeforeCheckIn(long daysBeforeCheckIn, String expectedRefund) {
        LocalDate checkIn = TODAY.plusDays(daysBeforeCheckIn);
        Booking booking = new Booking(
                new RoomType("Deluxe", 2, 5, new BigDecimal("500")),
                "Asha",
                "asha@example.com",
                new StayPeriod(checkIn, checkIn.plusDays(2)),
                2,
                1,
                new BigDecimal("1000.00"),
                LocalDateTime.of(2026, 12, 10, 9, 0));

        assertThat(policy.refundAmount(booking, TODAY)).isEqualByComparingTo(expectedRefund);
    }
}
