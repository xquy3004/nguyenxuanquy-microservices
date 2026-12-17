package com.example.paymentservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PaymentUpdateRequest(
        @NotBlank(message = "Trạng thái thanh toán không được để trống")
        @Pattern(regexp = "PENDING|PAID|REFUNDED|FAILED", message = "Trạng thái phải là PENDING, PAID, REFUNDED hoặc FAILED")
        String status
) {
}
