package com.example.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record OrderRequest(
    @NotEmpty(message = "Đơn hàng phải có sản phẩm")
    List<@NotNull @Valid OrderItemRequest> items
) {}
