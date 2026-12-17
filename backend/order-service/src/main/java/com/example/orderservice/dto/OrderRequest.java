package com.example.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record OrderRequest(
    @Positive(message = "Mã khách hàng phải lớn hơn 0")
    Long customerId,

    @NotEmpty(message = "Đơn hàng phải có sản phẩm")
    List<@NotNull @Valid OrderItemRequest> items
) {}
