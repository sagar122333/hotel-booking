package com.example.hotelbooking.strategy.payment;

import com.example.hotelbooking.enums.PaymentMethod;
import org.springframework.stereotype.Component;

@Component
public class UpiPaymentProcessor extends MockPaymentProcessor {

    public UpiPaymentProcessor() {
        super(PaymentMethod.UPI);
    }
}
