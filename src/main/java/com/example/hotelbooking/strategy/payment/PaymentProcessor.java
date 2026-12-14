package com.example.hotelbooking.strategy.payment;

import com.example.hotelbooking.enums.PaymentMethod;
import com.example.hotelbooking.model.PaymentOutcome;
import java.math.BigDecimal;

public interface PaymentProcessor {

    PaymentMethod method();

    PaymentOutcome charge(BigDecimal amount, String reference);

    String refund(String transactionId, BigDecimal amount);
}
