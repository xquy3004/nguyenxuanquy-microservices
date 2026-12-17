package com.example.paymentservice.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PaymentRequest(
        @NotNull(message = "Mã đơn hàng không được để trống")
        @Positive(message = "Mã đơn hàng phải lớn hơn 0")
        Long orderId,

        @Positive(message = "Số tiền thanh toán phải lớn hơn 0")
        BigDecimal amount,

        @NotBlank(message = "Phương thức thanh toán không được để trống")
        @Pattern(regexp = "COD|BANK_TRANSFER|QR", message = "Phương thức thanh toán phải là COD, BANK_TRANSFER hoặc QR")
        String method
) {
}
