package com.example.customerservice.dto;

import jakarta.validation.constraints.*;

public record CustomerRequest(
        @NotBlank(message = "Họ tên khách hàng không được để trống")
        @Size(max = 150, message = "Họ tên tối đa 150 ký tự")
        String fullName,

        @NotBlank(message = "Email không được để trống")
        @Email(message = "Định dạng email không hợp lệ")
        @Size(max = 150, message = "Email tối đa 150 ký tự")
        String email,

        @NotBlank(message = "Số điện thoại không được để trống")
        @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
        String phone,

        @Size(max = 300, message = "Địa chỉ tối đa 300 ký tự")
        String address,

        @Min(value = 0, message = "Điểm tích lũy phải lớn hơn hoặc bằng 0")
        Integer points
) {
}
