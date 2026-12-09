# Microservices Order Processing System

A simple order processing system built with Spring Boot, Apache Kafka, REST APIs, and AWS ECS Fargate.

## Tech Stack

- Java 21, Spring Boot 4, Maven
- Apache Kafka (Docker, KRaft)
- Spring Web, Spring Kafka, RestClient
- ConcurrentHashMap (in-memory storage)
- Docker, Amazon ECR, Amazon ECS Fargate

## Microservices

| Service | Port | Description |
|---|---|---|
| Product Service | 8081 | Product CRUD and inventory reservation |
| Order Service | 8082 | Order creation and workflow coordination |
| Shipping Service | 8083 | Shipment CRUD, deployed on AWS ECS Fargate |

## Communication Flow

1. Order Service creates an order with status `PENDING`.
2. Order Service publishes `ORDER_CREATED` to Kafka topic `order-events`.
3. Product Service consumes the event and reserves inventory.
4. Product Service publishes `INVENTORY_RESERVED` to Kafka topic `inventory-events`.
5. Order Service updates the order status to `CONFIRMED`.
6. Order Service calls Shipping Service synchronously using Spring RestClient.
7. Shipping Service creates a shipment and returns its ID.

## Run Locally

1. Start Docker Desktop and Kafka:

   `docker compose up -d`

2. Run the three Spring Boot applications in IntelliJ IDEA.

3. Configure the Shipping Service URL in `order-service/src/main/resources/application.properties`:

   `shipping.service.base-url=http://localhost:8083`

   For AWS testing, replace the URL with the deployed Shipping Service endpoint.

## API Endpoints

**Product Service — http://localhost:8081**

- `POST /api/products`
- `GET /api/products`
- `GET /api/products/{id}`
- `PUT /api/products/{id}`
- `DELETE /api/products/{id}`

**Order Service — http://localhost:8082**

- `POST /api/orders`
- `GET /api/orders/{id}`

**Shipping Service — Port 8083**

- `POST /api/shipments`
- `GET /api/shipments`
- `GET /api/shipments/{id}`
- `PUT /api/shipments/{id}`
- `DELETE /api/shipments/{id}`

## Example Test

Create a product:

`POST http://localhost:8081/api/products`

```json
{
  "name": "Laptop",
  "price": 999.99,
  "quantity": 10
}
```

Create an order:

`POST http://localhost:8082/api/orders`

```json
{
  "productId": 1,
  "quantity": 2,
  "shippingAddress": "123 Main Street"
}
```

Expected result:
- Product inventory decreases from 10 to 8.
- Order status changes from `PENDING` to `CONFIRMED`.
- A shipment is created by Shipping Service on AWS.
- The Order stores the returned `shipmentId`.
