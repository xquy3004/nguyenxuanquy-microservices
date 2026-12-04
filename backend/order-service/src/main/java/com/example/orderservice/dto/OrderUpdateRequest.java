package com.example.orderservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OrderUpdateRequest(
        @NotBlank(message = "Trạng thái đơn hàng không được để trống")
        @Size(max = 50, message = "Trạng thái tối đa 50 ký tự")
        String status
) {
}
