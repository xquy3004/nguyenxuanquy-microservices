package com.example.orderservice.dto;

public record CustomerResponse(
        Long id,
        String fullName,
        String email,
        String phone
) {
}
