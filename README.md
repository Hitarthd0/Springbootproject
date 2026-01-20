# Minimal E-Commerce Backend API

Spring Boot implementation of a minimal e-commerce backend with Product, Cart, Order, and Payment modules.

## Prerequisites

- Java 17+
- Maven
- MongoDB (running on `localhost:27017`)

## Project Structure

- `ecommerce-api`: Main application (Port 8080)
- `payment-mock`: Mock Payment Service (Port 8081)

## Setup & Run

### 1. Start MongoDB

Ensure MongoDB is running locally.
```bash
mongod
```

### 2. Start Mock Payment Service

```bash
cd payment-mock
mvn spring-boot:run
```
Service runs on `http://localhost:8081`.

### 3. Start E-Commerce API

Open a new terminal:
```bash
cd ecommerce-api
mvn spring-boot:run
```
API runs on `http://localhost:8080`.

## API Documentation

Import `E-Commerce_API.postman_collection.json` into Postman to test the endpoints.

### Key Endpoints

- **Product**: `POST /api/products`, `GET /api/products`
- **Cart**: `POST /api/cart/add`, `GET /api/cart/{userId}`, `DELETE /api/cart/{userId}/clear`
- **Order**: `POST /api/orders`, `GET /api/orders/{orderId}`
- **Payment**: `POST /api/payments/create`

## Testing Flow

1. Create a Product (`POST /api/products`) -> Copy ID.
2. Add to Cart (`POST /api/cart/add`) with productId.
3. Create Order (`POST /api/orders`). Response contains `id` (orderId).
4. Initiate Payment (`POST /api/payments/create`) with orderId.
    - Status will be `PENDING`.
5. Wait 3 seconds (Mock service simulates processing).
6. Check Order Status (`GET /api/orders/{orderId}`).
    - Status should upgrade to `PAID`.
