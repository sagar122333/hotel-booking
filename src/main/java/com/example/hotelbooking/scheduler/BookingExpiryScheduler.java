package com.example.hotelbooking.scheduler;

import com.example.hotelbooking.service.BookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingExpiryScheduler {

    private final BookingService bookingService;

    @Scheduled(fixedDelayString = "${hotel.booking.expiry-scan-interval:PT1M}")
    public void expireStaleBookings() {
        int expired = bookingService.expireStaleBookings();
        if (expired > 0) {
            log.info("Expired {} unpaid bookings", expired);
        }
    }
}
