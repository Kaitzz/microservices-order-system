package com.example.order_service.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShippingResponse {

    private Long id;
    private Long orderId;
    private String shippingAddress;
    private String status;
}
