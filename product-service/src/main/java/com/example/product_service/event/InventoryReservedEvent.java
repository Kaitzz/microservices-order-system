package com.example.product_service.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InventoryReservedEvent {
    private String eventId;
    private String eventType;
    private Long orderId;
    private Long productId;
    private int reservedQuantity;
    private int remainingQuantity;
    private String createdAt;
}
