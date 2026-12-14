package com.example.hotelbooking.dto.request;

import com.example.hotelbooking.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;

public record PaymentRequest(@NotNull PaymentMethod method) {
}
