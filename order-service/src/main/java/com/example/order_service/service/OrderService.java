package com.example.order_service.service;

import com.example.order_service.dto.ShippingRequest;
import com.example.order_service.dto.ShippingResponse;
import com.example.order_service.model.Order;
import com.example.order_service.event.OrderCreatedEvent;
import org.springframework.stereotype.Service;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class OrderService {

    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;
    private final RestClient restClient;

    public OrderService(KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate,
                        RestClient restClient) {
        this.kafkaTemplate = kafkaTemplate;
        this.restClient = restClient;
    }

    private final Map<Long, Order> orders = new ConcurrentHashMap<>();

    private final AtomicLong idGenerator = new AtomicLong(1001);

    public Order createOrder(Order order) {
        Long id = idGenerator.getAndIncrement();

        order.setId(id);
        order.setStatus("PENDING");
        order.setShipmentId(null);
        order.setCreatedAt(LocalDateTime.now());

        orders.put(id, order);

        OrderCreatedEvent event = new OrderCreatedEvent(
                UUID.randomUUID().toString(),
                "ORDER_CREATED",
                order.getId(),
                order.getProductId(),
                order.getQuantity(),
                order.getCreatedAt().toString()
        );

        kafkaTemplate.send("order-events", order.getId().toString(), event);

        return order;
    }

    public Order getOrderById(Long id) {
        return orders.get(id);
    }

    public void confirmOrder(Long orderId) {
        Order order = orders.get(orderId);

        if (order == null) {
            System.out.println("Order not found" + orderId);
            return;
        }

        if ("CONFIRMED".equals(order.getStatus())) {
            return;
        }

        order.setStatus("CONFIRMED");
        System.out.println("Order " + orderId + " updated to CONFIRMED");

        ShippingRequest request = new ShippingRequest(
                orderId, order.getShippingAddress()
        );

        ShippingResponse response = restClient.post().uri("/api/shipments").body(request)
                .retrieve().body(ShippingResponse.class);

        if (response != null) {
            order.setShipmentId(response.getId());
            System.out.println("Shipment " + response.getId() + " created for order " + orderId);
        }
    }
}
