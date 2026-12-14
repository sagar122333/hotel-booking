package com.example.hotelbooking.config;

import java.math.BigDecimal;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("hotel.payment")
public record PaymentProperties(@DefaultValue("50000") BigDecimal walletLimit) {
}
