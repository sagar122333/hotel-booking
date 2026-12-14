package com.example.hotelbooking.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("hotel.booking")
public record BookingProperties(@DefaultValue("15m") Duration paymentHold) {
}
