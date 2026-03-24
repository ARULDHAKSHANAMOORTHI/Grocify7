# Smart Grocery Management System - API Documentation

## Overview
Smart Grocery Management System is a comprehensive platform for managing grocery operations including suppliers, inventory, orders, delivery, and customer management. The system provides REST APIs for all major operations.

## API Documentation

### Access Swagger UI
Once the application is running, you can access the interactive Swagger UI at:
```
http://localhost:8080/swagger-ui.html
```

### Access OpenAPI JSON
The OpenAPI specification (JSON format) is available at:
```
http://localhost:8080/v3/api-docs
```

---

## API Endpoints

### 1. Authentication & Registration

#### Register User
- **Endpoint:** `POST /api/v1/auth/register`
- **Description:** Register a new user in the system
- **Request Body:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123",
  "phone": "+1234567890",
  "role": "CUSTOMER"
}
```
- **Response:** 
```json
{
  "success": true,
  "message": "Registration successful! Please login."
}
```

#### Health Check
- **Endpoint:** `GET /api/v1/auth/health`
- **Description:** Check if API is running
- **Response:**
```json
{
  "success": true,
  "message": "API is running"
}
```

**Available Roles:**
- `CUSTOMER` - Customer for shopping
- `SUPPLIER` - Supplier for product submission
- `INVENTORY_MANAGER` - Manages warehouse inventory
- `DELIVERY_AGENT` - Handles deliveries
- `ADMIN` - System administrator

---

### 2. Product Catalog

#### Get All Products
- **Endpoint:** `GET /api/v1/products`
- **Parameters:** 
  - `keyword` (optional) - Search keyword
- **Response:** List of products

#### Get Product by ID
- **Endpoint:** `GET /api/v1/products/{id}`
- **Response:** Product details

#### Search Products
- **Endpoint:** `GET /api/v1/products/search`
- **Parameters:**
  - `keyword` (required) - Search term
- **Response:** List of matching products

**Product Schema:**
```json
{
  "id": 1,
  "name": "Organic Apples",
  "description": "Fresh organic apples",
  "pictureUrl": "https://example.com/image.jpg",
  "price": 5.99,
  "currentStock": 50,
  "minQuantity": 1,
  "maxQuantity": 100,
  "active": true
}
```

---

### 3. Customer Operations

#### View Shopping Cart
- **Endpoint:** `GET /api/v1/customer/cart`
- **Auth:** Required (Customer)

#### Add Item to Cart
- **Endpoint:** `POST /api/v1/customer/cart/add`
- **Auth:** Required (Customer)
- **Request Body:**
```json
{
  "productId": 1,
  "quantity": 2
}
```
- **Response:**
```json
{
  "success": true,
  "message": "Item added to cart successfully"
}
```

#### Remove Item from Cart
- **Endpoint:** `DELETE /api/v1/customer/cart/items/{id}`
- **Auth:** Required (Customer)
- **Parameters:**
  - `id` - Cart item ID
- **Response:**
```json
{
  "success": true,
  "message": "Item removed successfully"
}
```

#### Place Order
- **Endpoint:** `POST /api/v1/customer/orders`
- **Auth:** Required (Customer)
- **Request Body:**
```json
{
  "deliveryName": "Jane Doe",
  "deliveryPhone": "+1987654321",
  "deliveryAddress": "123 Main St, New York, NY 10001"
}
```
- **Response:** Order details with ID

#### Make Payment
- **Endpoint:** `POST /api/v1/customer/orders/{id}/payment`
- **Auth:** Required (Customer)
- **Parameters:**
  - `id` - Order ID
- **Request Body:**
```json
{
  "method": "CREDIT_CARD",
  "transactionId": "TXN123456789"
}
```
- **Payment Methods:**
  - `CREDIT_CARD`
  - `DEBIT_CARD`
  - `NET_BANKING`
  - `UPI`

#### Get Order History
- **Endpoint:** `GET /api/v1/customer/orders`
- **Auth:** Required (Customer)
- **Response:** List of customer's orders

**Order Schema:**
```json
{
  "id": 1,
  "customerName": "John Doe",
  "deliveryName": "Jane Doe",
  "deliveryPhone": "+1987654321",
  "deliveryAddress": "123 Main St, New York, NY 10001",
  "totalAmount": 99.99,
  "status": "PENDING",
  "paymentStatus": "PENDING",
  "deliveryAgentName": "Mike Johnson",
  "placedAt": "2024-01-15T10:30:00",
  "items": [
    {
      "productId": 1,
      "productName": "Organic Apples",
      "quantity": 5,
      "unitPrice": 5.99,
      "subtotal": 29.95
    }
  ]
}
```

---

### 4. Supplier Operations

#### Get Supplier Dashboard
- **Endpoint:** `GET /api/v1/supplier/dashboard`
- **Auth:** Required (Supplier)

#### Get My Submissions
- **Endpoint:** `GET /api/v1/supplier/submissions`
- **Auth:** Required (Supplier)
- **Response:** List of product submissions

#### Submit Product
- **Endpoint:** `POST /api/v1/supplier/products`
- **Auth:** Required (Supplier)
- **Request Body:**
```json
{
  "name": "Organic Bananas",
  "description": "Fresh organic bananas from local farm",
  "quantity": 100,
  "expiryDate": "2024-12-31",
  "transportMode": "TRUCK",
  "location": "New York Warehouse A",
  "pricePerUnit": 2.50
}
```
- **Transport Modes:** `TRUCK`, `REFRIGERATED_TRUCK`, `BIKE`, `VAN`, `SHIP`

#### Get Payment History
- **Endpoint:** `GET /api/v1/supplier/payments`
- **Auth:** Required (Supplier)
- **Response:** List of payments

#### Get Payment Details
- **Endpoint:** `GET /api/v1/supplier/payments/{id}`
- **Auth:** Required (Supplier)
- **Parameters:**
  - `id` - Payment ID

---

### 5. Admin Operations

#### Get Admin Dashboard
- **Endpoint:** `GET /api/v1/admin/dashboard`
- **Auth:** Required (Admin)

#### Get All Supplier Products
- **Endpoint:** `GET /api/v1/admin/supplier-products`
- **Auth:** Required (Admin)

#### Approve Supplier Product
- **Endpoint:** `PUT /api/v1/admin/supplier-products/{id}/approve`
- **Auth:** Required (Admin)
- **Parameters:**
  - `id` - Product ID
  - `remarks` (optional) - Approval remarks

#### Reject Supplier Product
- **Endpoint:** `PUT /api/v1/admin/supplier-products/{id}/reject`
- **Auth:** Required (Admin)
- **Parameters:**
  - `id` - Product ID
  - `remarks` (required) - Rejection reason

#### Process Payment to Supplier
- **Endpoint:** `PUT /api/v1/admin/supplier-products/{id}/pay`
- **Auth:** Required (Admin)
- **Parameters:**
  - `id` - Product ID

#### Get All Orders
- **Endpoint:** `GET /api/v1/admin/orders`
- **Auth:** Required (Admin)

#### Get Free Delivery Agents
- **Endpoint:** `GET /api/v1/admin/delivery-agents/free`
- **Auth:** Required (Admin)

#### Assign Delivery Agent
- **Endpoint:** `POST /api/v1/admin/orders/{id}/assign-agent`
- **Auth:** Required (Admin)
- **Parameters:**
  - `id` - Order ID
  - `agentId` (required) - Delivery Agent ID

#### Get Stock Alerts
- **Endpoint:** `GET /api/v1/admin/stock-alerts/expiring`
- **Auth:** Required (Admin)
- **Description:** Get products expiring soon

- **Endpoint:** `GET /api/v1/admin/stock-alerts/critical`
- **Auth:** Required (Admin)
- **Description:** Get products with critical/low stock

---

### 6. Inventory Management

#### Get Inventory Dashboard
- **Endpoint:** `GET /api/v1/inventory/dashboard`
- **Auth:** Required (Inventory Manager)

#### Get All Stock
- **Endpoint:** `GET /api/v1/inventory/stock`
- **Auth:** Required (Inventory Manager)

#### Get Expiring Stock
- **Endpoint:** `GET /api/v1/inventory/stock/expiring`
- **Auth:** Required (Inventory Manager)

#### Get Critical Stock
- **Endpoint:** `GET /api/v1/inventory/stock/critical`
- **Auth:** Required (Inventory Manager)

#### Get Pending Orders
- **Endpoint:** `GET /api/v1/inventory/orders/pending`
- **Auth:** Required (Inventory Manager)

#### Mark Order as Loaded
- **Endpoint:** `PUT /api/v1/inventory/orders/{id}/loaded`
- **Auth:** Required (Inventory Manager)
- **Parameters:**
  - `id` - Order ID

#### Get Approved Supplier Products
- **Endpoint:** `GET /api/v1/inventory/supplier-products/approved`
- **Auth:** Required (Inventory Manager)

#### Confirm Receipt
- **Endpoint:** `PUT /api/v1/inventory/supplier-products/{id}/confirm-receipt`
- **Auth:** Required (Inventory Manager)
- **Parameters:**
  - `id` - Product ID
  - `location` (optional, default: "General Warehouse") - Storage location

---

### 7. Delivery Management

#### Get My Assignments
- **Endpoint:** `GET /api/v1/delivery/assignments`
- **Auth:** Required (Delivery Agent)

#### Mark Delivery as Completed
- **Endpoint:** `PUT /api/v1/delivery/assignments/{id}/delivered`
- **Auth:** Required (Delivery Agent)
- **Parameters:**
  - `id` - Delivery Assignment ID

#### Get Delivery Dashboard
- **Endpoint:** `GET /api/v1/delivery/dashboard`
- **Auth:** Required (Delivery Agent)

---

## Authentication

All endpoints marked with "Auth: Required" need authentication. Use Spring Security with JWT tokens (or your configured authentication mechanism).

The system uses role-based access control (RBAC). Each endpoint is protected based on user roles.

---

## Response Format

All API responses follow this standard format:

### Success Response
```json
{
  "success": true,
  "message": "Operation successful",
  "data": { /* response data */ }
}
```

### Error Response
```json
{
  "success": false,
  "message": "Error description"
}
```

---

## HTTP Status Codes

- `200 OK` - Request successful
- `201 Created` - Resource created
- `400 Bad Request` - Invalid request parameters
- `401 Unauthorized` - Authentication required
- `403 Forbidden` - Insufficient permissions
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server error

---

## Running the Application

### Prerequisites
- Java 17 or higher
- MySQL 8.0+
- Maven 3.8+

### Build
```bash
mvn clean install
```

### Run
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Access Swagger UI
Once running, open: `http://localhost:8080/swagger-ui.html`

---

## Dependencies
- Spring Boot 3.2.0
- Spring Security
- Spring Data JPA
- MySQL Connector
- Springdoc OpenAPI 2.1.0 (Swagger)
- Lombok
- Thymeleaf

---

## Database Entities

The system manages the following entities:
- **User** - User accounts with roles
- **Product** - Published products for sale
- **SupplierProduct** - Products submitted by suppliers
- **Order** - Customer orders
- **OrderItem** - Individual items in orders
- **Cart** - Customer shopping carts
- **CartItem** - Items in shopping carts
- **Payment** - Order payments
- **SupplierPayment** - Supplier payments
- **Delivery** - Delivery assignments
- **WarehouseStock** - Inventory stock levels
- **Message** - System messages

---

## Development

The project structure:
```
src/main/java/com/smartgrocery/
├── config/          # Configuration classes
├── controller/      # Web controllers (Thymeleaf)
├── controller/api/  # REST API controllers
├── dto/            # Data Transfer Objects
│   ├── request/
│   └── response/
├── entity/         # JPA entities
├── enums/          # Enumerations
├── repository/     # Data access layer
└── service/        # Business logic
```

---

## Version
1.0.0

## Author
Arul

## License
Apache 2.0
