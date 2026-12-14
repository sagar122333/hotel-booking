package com.example.hotelbooking.model;

import com.example.hotelbooking.exception.InvalidRequestException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.stream.Stream;

public record StayPeriod(LocalDate checkIn, LocalDate checkOut) {

    private static final int MAX_NIGHTS = 30;

    public StayPeriod {
        if (!checkOut.isAfter(checkIn)) {
            throw new InvalidRequestException("Check-out must be after check-in");
        }
        if (ChronoUnit.DAYS.between(checkIn, checkOut) > MAX_NIGHTS) {
            throw new InvalidRequestException("Stay cannot exceed %d nights".formatted(MAX_NIGHTS));
        }
    }

    public static StayPeriod upcoming(LocalDate checkIn, LocalDate checkOut, LocalDate today) {
        if (checkIn.isBefore(today)) {
            throw new InvalidRequestException("Check-in cannot be in the past");
        }
        return new StayPeriod(checkIn, checkOut);
    }

    public Stream<LocalDate> nights() {
        return checkIn.datesUntil(checkOut);
    }
}
