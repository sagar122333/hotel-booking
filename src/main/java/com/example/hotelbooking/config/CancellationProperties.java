package com.example.hotelbooking.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("hotel.cancellation")
public record CancellationProperties(@DefaultValue("7") @Min(0) int fullRefundDays,
                                     @DefaultValue("2") @Min(0) int partialRefundDays,
                                     @DefaultValue("50") @Min(0) @Max(100) int partialRefundPercent) {
}
