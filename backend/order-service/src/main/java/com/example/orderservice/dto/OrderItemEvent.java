package com.example.orderservice.dto;

public record OrderItemEvent(
        Long productId,
        Integer quantity
) {
}
