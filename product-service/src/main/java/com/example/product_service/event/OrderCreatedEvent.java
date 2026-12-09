package com.example.product_service.event;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OrderCreatedEvent {

    private String eventId;
    private String eventType;
    private Long orderId;
    private Long productId;
    private int quantity;
    private String createdAt;

}
