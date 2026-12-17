package com.example.paymentservice.dto;

import java.math.BigDecimal;

public record OrderResponse(
        Long id,
        Long customerId,
        String status,
        BigDecimal totalAmount
) {
}
