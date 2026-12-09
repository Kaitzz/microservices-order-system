package com.example.order_service.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class Order {

    private Long id;
    private Long productId;
    private int quantity;
    private String shippingAddress;
    private String status;
    private Long shipmentId;
    private LocalDateTime createdAt;
}
