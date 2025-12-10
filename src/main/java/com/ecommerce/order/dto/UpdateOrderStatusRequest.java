package com.ecommerce.order.dto;

import lombok.Data;
import jakarta.validation.constraints.*;

@Data
public class UpdateOrderStatusRequest {
    @NotBlank(message = "Trạng thái không được để trống")
    private String status;
}