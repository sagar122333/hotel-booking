package com.example.hotelbooking.strategy.payment;

import com.example.hotelbooking.enums.PaymentMethod;
import org.springframework.stereotype.Component;

@Component
public class CardPaymentProcessor extends MockPaymentProcessor {

    public CardPaymentProcessor() {
        super(PaymentMethod.CARD);
    }
}
