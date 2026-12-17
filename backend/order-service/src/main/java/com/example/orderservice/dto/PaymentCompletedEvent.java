package com.example.orderservice.dto;

import java.math.BigDecimal;

public record PaymentCompletedEvent(
        Long paymentId,
        Long orderId,
        BigDecimal amount,
        String method
) {
}
