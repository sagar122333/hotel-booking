package com.example.hotelbooking.strategy.cancellation;

import com.example.hotelbooking.entity.Booking;
import java.math.BigDecimal;
import java.time.LocalDate;

public interface CancellationPolicy {

    BigDecimal refundAmount(Booking booking, LocalDate today);
}
