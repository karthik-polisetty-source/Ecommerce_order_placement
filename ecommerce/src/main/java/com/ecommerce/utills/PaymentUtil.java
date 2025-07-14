package com.ecommerce.utills;

import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class PaymentUtil {

    private final Random random = new Random();

    public boolean processPayment(Long userId, double amount) {
        return random.nextInt(100) < 80;
    }

}
