# E-Commerce Backend API

A minimal e-commerce backend system built with Spring Boot and MongoDB.

## Features

- ✅ Product management (create, list, search)
- ✅ Shopping cart (add, view, clear)
- ✅ Order management (create from cart, view, cancel)
- ✅ Payment processing with mock service
- ✅ Webhook integration for payment callbacks
- ✅ Automatic order status updates

## Tech Stack

- Java 17
- Spring Boot 3.2.0
- MongoDB
- Maven

## Prerequisites

- Java 17+
- MongoDB running on `localhost:27017`
- Maven 3.x

## Quick Start

```bash
# Start MongoDB (if not running)
mongod

# Run the application
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`

## API Endpoints

### Products
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/products` | Create product |
| GET | `/api/products` | List all products |
| GET | `/api/products/{id}` | Get product by ID |
| GET | `/api/products/search?q=` | Search products |

### Cart
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/cart/add` | Add item to cart |
| GET | `/api/cart/{userId}` | Get user's cart |
| DELETE | `/api/cart/{userId}/clear` | Clear cart |

### Orders
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/orders` | Create order from cart |
| GET | `/api/orders/{orderId}` | Get order details |
| GET | `/api/orders/user/{userId}` | Get user's orders |
| POST | `/api/orders/{orderId}/cancel` | Cancel order |

### Payments
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/payments/create` | Create payment |
| GET | `/api/payments/order/{orderId}` | Get payment by order |

### Webhooks
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/webhooks/payment` | Payment webhook callback |

## Complete Flow Example

```bash
# 1. Create a product
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Laptop","description":"Gaming Laptop","price":50000.0,"stock":10}'

# 2. Add to cart (use the product ID from step 1)
curl -X POST http://localhost:8080/api/cart/add \
  -H "Content-Type: application/json" \
  -d '{"userId":"user123","productId":"PRODUCT_ID","quantity":2}'

# 3. View cart
curl http://localhost:8080/api/cart/user123

# 4. Create order
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"userId":"user123"}'

# 5. Create payment (use order ID from step 4)
curl -X POST http://localhost:8080/api/payments/create \
  -H "Content-Type: application/json" \
  -d '{"orderId":"ORDER_ID","amount":100000.0}'

# 6. Check order status (wait 3 seconds for webhook)
curl http://localhost:8080/api/orders/ORDER_ID
```

## Order Status Flow

```
CREATED → PAID (on successful payment)
CREATED → FAILED (on failed payment)
CREATED → CANCELLED (on manual cancellation)
```

## Payment Status Flow

```
PENDING → SUCCESS (webhook received)
PENDING → FAILED (webhook received)
```
