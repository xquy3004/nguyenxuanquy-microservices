package com.example.customerservice.dto;

public record CustomerResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        String address,
        Integer points
) {
}
