package com.example.order_service.kafka;

import com.example.order_service.event.InventoryReservedEvent;
import com.example.order_service.service.OrderService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class InventoryEventConsumer {

    private final ObjectMapper objectMapper;
    private final OrderService orderService;

    public InventoryEventConsumer(ObjectMapper objectMapper, OrderService orderService) {
        this.objectMapper = objectMapper;
        this.orderService = orderService;
    }

    @KafkaListener(topics = "inventory-events")
    public void consumeInventoryReserved(String message) throws Exception{

        InventoryReservedEvent event = objectMapper.readValue(message, InventoryReservedEvent.class);

        System.out.println("Received INVENTORY_RESERVED event for order " + event.getOrderId());

        orderService.confirmOrder(event.getOrderId());
    }
}
