package com.example.hotelbooking.strategy.cancellation;

import com.example.hotelbooking.config.CancellationProperties;
import com.example.hotelbooking.entity.Booking;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TieredCancellationPolicy implements CancellationPolicy {

    private static final int FULL_REFUND_PERCENT = 100;
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final CancellationProperties properties;

    @Override
    public BigDecimal refundAmount(Booking booking, LocalDate today) {
        long daysBeforeCheckIn = ChronoUnit.DAYS.between(today, booking.getCheckIn());
        return booking.getTotalAmount()
                .multiply(BigDecimal.valueOf(refundPercent(daysBeforeCheckIn)))
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }

    private int refundPercent(long daysBeforeCheckIn) {
        if (daysBeforeCheckIn >= properties.fullRefundDays()) {
            return FULL_REFUND_PERCENT;
        }
        if (daysBeforeCheckIn >= properties.partialRefundDays()) {
            return properties.partialRefundPercent();
        }
        return 0;
    }
}
