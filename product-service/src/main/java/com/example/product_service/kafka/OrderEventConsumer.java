package com.example.product_service.kafka;

import com.example.product_service.event.OrderCreatedEvent;
import com.example.product_service.event.InventoryReservedEvent;
import com.example.product_service.model.Product;
import com.example.product_service.service.ProductService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class OrderEventConsumer {

    private final ObjectMapper objectMapper;
    private final ProductService productService;
    private final KafkaTemplate<String, InventoryReservedEvent> kafkaTemplate;

    public OrderEventConsumer(ObjectMapper objectMapper, ProductService productService, KafkaTemplate<String, InventoryReservedEvent> kafkaTemplate) {
        this.objectMapper = objectMapper;
        this.productService = productService;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = "order-events")
    public void consumeOrderCreated(String message) throws Exception{

        OrderCreatedEvent event = objectMapper.readValue(message,OrderCreatedEvent.class);
        System.out.println("Received OrderCreatedEvent for order:" + event.getOrderId());

        boolean reserved = productService.reserveInventory(event.getProductId(), event.getQuantity());

        if (reserved){

            Product product = productService.getProductById(event.getProductId());

            InventoryReservedEvent inventoryEvent = new InventoryReservedEvent(
                    UUID.randomUUID().toString(),
                    "INVENTORY_RESERVED",
                    event.getOrderId(),
                    event.getProductId(),
                    event.getQuantity(),
                    product.getQuantity(),
                    LocalDateTime.now().toString()
            );

            kafkaTemplate.send(
                    "inventory-events",
                    event.getOrderId().toString(),
                    inventoryEvent
            );

            System.out.println(
                    "Published INVENTORY_RESERVED event for order " + event.getOrderId()
            );

        } else {
            System.out.println("Inventory reserved unsuccessfully for order " + event.getOrderId());
        }
    }
}
