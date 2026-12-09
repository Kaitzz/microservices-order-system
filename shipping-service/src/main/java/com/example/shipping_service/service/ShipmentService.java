package com.example.shipping_service.service;

import com.example.shipping_service.model.Shipment;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ShipmentService {

    private final Map<Long, Shipment> shipments = new ConcurrentHashMap<>();

    private final AtomicLong idGenerator  = new AtomicLong(5001);

    public Shipment createShipment(Shipment shipment) {
        Long id = idGenerator.getAndIncrement();

        shipment.setId(id);
        shipment.setStatus("CREATED");
        shipment.setCreatedAt(LocalDateTime.now());

        shipments.put(id, shipment);
        return shipment;
    }

    public Collection<Shipment> getAllShipments() {
        return shipments.values();
    }

    public Shipment getShipmentById(Long id) {
        return shipments.get(id);
    }

    public Shipment updateShipment(Long id, Shipment updatedShipment) {
        Shipment existingShipment = shipments.get(id);

        if (existingShipment == null) {
            return null;
        }

        existingShipment.setShippingAddress(updatedShipment.getShippingAddress());

        return existingShipment;
    }

    public void deleteShipment(Long id) {
        shipments.remove(id);
    }
}
