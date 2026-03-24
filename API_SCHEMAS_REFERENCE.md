# API Schemas & Data Models Reference

## Data Types & Enumerations

### User Roles
```
CUSTOMER - End customer for shopping
SUPPLIER - Supplier for product submission
INVENTORY_MANAGER - Warehouse inventory manager
DELIVERY_AGENT - Delivery personnel
ADMIN - System administrator
```

### Order Status
```
PENDING - Order placed, awaiting processing
CONFIRMED - Order confirmed and paid
PROCESSING - Being processed
SHIPPED - Out for delivery
DELIVERED - Successfully delivered
CANCELLED - Order cancelled
```

### Payment Status
```
PENDING - Payment not yet made
COMPLETED - Payment successful
FAILED - Payment failed
REFUNDED - Payment refunded
```

### Transport Modes
```
TRUCK - Standard truck transport
REFRIGERATED_TRUCK - For temperature-sensitive items
BIKE - Bicycle/motorcycle delivery
VAN - Van transport
SHIP - Sea transport (for bulk orders)
```

### Payment Methods
```
CREDIT_CARD - Credit card payment
DEBIT_CARD - Debit card payment
NET_BANKING - Online banking transfer
UPI - Unified Payments Interface
```

---

## Detailed Request/Response Schemas

### 1. Registration Request
```json
{
  "name": "string (required)",
  "email": "string (required, valid email format)",
  "password": "string (required, min 6 chars)",
  "phone": "string (optional)",
  "role": "CUSTOMER|SUPPLIER|INVENTORY_MANAGER|DELIVERY_AGENT|ADMIN (required)"
}
```

**Example:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "SecurePass123!",
  "phone": "+1-800-123-4567",
  "role": "CUSTOMER"
}
```

---

### 2. Cart Item Request
```json
{
  "productId": "number (required, valid product ID)",
  "quantity": "number (required, minimum 1)"
}
```

**Example:**
```json
{
  "productId": 42,
  "quantity": 5
}
```

---

### 3. Order Request
```json
{
  "deliveryName": "string (required)",
  "deliveryPhone": "string (required, valid phone)",
  "deliveryAddress": "string (required, min 10 chars)"
}
```

**Example:**
```json
{
  "deliveryName": "Jane Smith",
  "deliveryPhone": "+1-888-555-1234",
  "deliveryAddress": "456 Oak Avenue, Suite 500, Los Angeles, CA 90001"
}
```

---

### 4. Payment Request
```json
{
  "method": "CREDIT_CARD|DEBIT_CARD|NET_BANKING|UPI (required)",
  "transactionId": "string (optional)"
}
```

**Example:**
```json
{
  "method": "CREDIT_CARD",
  "transactionId": "TXN20240115001234"
}
```

---

### 5. Supplier Product Request
```json
{
  "name": "string (required)",
  "description": "string (optional)",
  "quantity": "number (required, minimum 1)",
  "expiryDate": "date (required, format: YYYY-MM-DD)",
  "transportMode": "TRUCK|REFRIGERATED_TRUCK|BIKE|VAN|SHIP (required)",
  "location": "string (required)",
  "pricePerUnit": "decimal (required, minimum 0.01)"
}
```

**Example:**
```json
{
  "name": "Organic Tomatoes",
  "description": "Fresh organic tomatoes harvested daily",
  "quantity": 250,
  "expiryDate": "2024-03-30",
  "transportMode": "REFRIGERATED_TRUCK",
  "location": "Central Warehouse, Zone A",
  "pricePerUnit": 3.50
}
```

---

### 6. Product Response
```json
{
  "id": "number",
  "name": "string",
  "description": "string",
  "pictureUrl": "string (URL)",
  "price": "decimal (2 decimal places)",
  "currentStock": "number",
  "minQuantity": "number",
  "maxQuantity": "number",
  "active": "boolean"
}
```

**Example:**
```json
{
  "id": 1,
  "name": "Organic Apples",
  "description": "Fresh organic apples from local farm",
  "pictureUrl": "https://cdn.example.com/products/apples.jpg",
  "price": 5.99,
  "currentStock": 150,
  "minQuantity": 1,
  "maxQuantity": 100,
  "active": true
}
```

---

### 7. Order Response
```json
{
  "id": "number",
  "customerName": "string",
  "deliveryName": "string",
  "deliveryPhone": "string",
  "deliveryAddress": "string",
  "totalAmount": "decimal",
  "status": "PENDING|CONFIRMED|PROCESSING|SHIPPED|DELIVERED|CANCELLED",
  "paymentStatus": "PENDING|COMPLETED|FAILED|REFUNDED",
  "deliveryAgentName": "string|null",
  "placedAt": "datetime (ISO 8601)",
  "items": [
    {
      "productId": "number",
      "productName": "string",
      "quantity": "number",
      "unitPrice": "decimal",
      "subtotal": "decimal"
    }
  ]
}
```

**Example:**
```json
{
  "id": 101,
  "customerName": "John Doe",
  "deliveryName": "Jane Smith",
  "deliveryPhone": "+1-888-555-1234",
  "deliveryAddress": "456 Oak Avenue, Suite 500, Los Angeles, CA 90001",
  "totalAmount": 149.95,
  "status": "CONFIRMED",
  "paymentStatus": "COMPLETED",
  "deliveryAgentName": "Mike Johnson",
  "placedAt": "2024-01-15T14:30:00",
  "items": [
    {
      "productId": 1,
      "productName": "Organic Apples",
      "quantity": 5,
      "unitPrice": 5.99,
      "subtotal": 29.95
    },
    {
      "productId": 3,
      "productName": "Organic Bananas",
      "quantity": 4,
      "unitPrice": 2.50,
      "subtotal": 10.00
    }
  ]
}
```

---

### 8. API Response Wrapper
All API responses follow this structure:

**Success Response:**
```json
{
  "success": true,
  "message": "Operation description",
  "data": {} // or null
}
```

**Error Response:**
```json
{
  "success": false,
  "message": "Error description"
}
```

**Examples:**

Success with data:
```json
{
  "success": true,
  "message": "Product retrieved successfully",
  "data": {
    "id": 1,
    "name": "Organic Apples",
    ...
  }
}
```

Success without data:
```json
{
  "success": true,
  "message": "Item added to cart successfully",
  "data": null
}
```

Error:
```json
{
  "success": false,
  "message": "Product not found with ID: 999"
}
```

---

## Validation Rules

### Text Fields
- `name`: 1-255 characters, required
- `email`: Valid email format, required
- `password`: Minimum 6 characters, required
- `description`: 0-1000 characters, optional
- `phone`: Valid phone format, optional
- `deliveryAddress`: Minimum 10 characters, required

### Numeric Fields
- `quantity`: Integer, minimum 1, required
- `price`: Decimal with max 2 decimal places, minimum 0.01, required
- `currentStock`: Integer, minimum 0
- `minQuantity`: Integer, minimum 0
- `maxQuantity`: Integer, minimum 1

### Date Fields
- `expiryDate`: ISO 8601 format (YYYY-MM-DD), future date, required
- `placedAt`: ISO 8601 format with time, automatically set

### Boolean Fields
- `active`: true or false
- `success`: true or false

---

## HTTP Status Codes

### Success Codes
- **200 OK** - Request successful, data returned
- **201 Created** - Resource created successfully

### Client Error Codes
- **400 Bad Request** - Invalid request data
  ```json
  {
    "success": false,
    "message": "Quantity must be at least 1"
  }
  ```

- **401 Unauthorized** - Authentication required
  ```json
  {
    "success": false,
    "message": "Authentication required"
  }
  ```

- **403 Forbidden** - Insufficient permissions
  ```json
  {
    "success": false,
    "message": "You do not have permission to perform this action"
  }
  ```

- **404 Not Found** - Resource not found
  ```json
  {
    "success": false,
    "message": "Product not found with ID: 999"
  }
  ```

### Server Error Code
- **500 Internal Server Error** - Server error occurred
  ```json
  {
    "success": false,
    "message": "An unexpected error occurred"
  }
  ```

---

## Database Field Types

### String Fields
- `VARCHAR(255)` - Short text
- `TEXT` - Longer text
- `LONGTEXT` - Very long text

### Numeric Fields
- `INT` - Whole numbers
- `BIGINT` - Large whole numbers
- `DECIMAL(19,2)` - Money amounts

### Date/Time Fields
- `DATE` - Date only (YYYY-MM-DD)
- `DATETIME` - Date and time
- `TIMESTAMP` - Auto-set timestamp

### Boolean Fields
- `BOOLEAN` - true/false

### Enum Fields
- Stored as VARCHAR with predefined values

---

## Entity Relationships

### User
- One user can have many Orders
- One user can have one Cart
- One user can have many Messages

### Product
- One product can be in many OrderItems
- One product can be in many CartItems

### Order
- One order belongs to one User
- One order can have many OrderItems
- One order has one Payment

### Cart
- One cart belongs to one User
- One cart can have many CartItems

### SupplierProduct
- One supplier submits many products
- Supplier products can be published as Products

### Delivery
- One delivery agent can have many Deliveries
- One delivery is assigned to one Order

### WarehouseStock
- Tracks inventory levels
- Links products to warehouse locations

---

## Common Use Cases with Schemas

### Use Case 1: Customer Registers and Orders

1. **Register:**
   ```json
   POST /api/v1/auth/register
   {
     "name": "Alice Cooper",
     "email": "alice@example.com",
     "password": "SecurePassword123",
     "role": "CUSTOMER"
   }
   ```

2. **Browse Products:**
   ```
   GET /api/v1/products
   Returns: Array of ProductResponse
   ```

3. **Add to Cart:**
   ```json
   POST /api/v1/customer/cart/add
   {
     "productId": 5,
     "quantity": 3
   }
   ```

4. **Place Order:**
   ```json
   POST /api/v1/customer/orders
   {
     "deliveryName": "Alice Cooper",
     "deliveryPhone": "+1-555-0123",
     "deliveryAddress": "789 Pine Street, Suite 200, Boston, MA 02101"
   }
   Returns: OrderResponse with ID
   ```

5. **Make Payment:**
   ```json
   POST /api/v1/customer/orders/125/payment
   {
     "method": "CREDIT_CARD",
     "transactionId": "TXN20240115005432"
   }
   ```

---

## Pagination (Future Enhancement)

When pagination is added, responses will include:
```json
{
  "success": true,
  "message": "Products retrieved",
  "data": {
    "content": [...],
    "pageNumber": 1,
    "pageSize": 20,
    "totalElements": 150,
    "totalPages": 8
  }
}
```

---

## Rate Limiting (Future Enhancement)

Rate limit headers in responses:
```
X-RateLimit-Limit: 1000
X-RateLimit-Remaining: 999
X-RateLimit-Reset: 1705329600
```

---

## Version History

### v1.0.0 (Current)
- All 40+ endpoints documented
- Full schema definitions
- Validation rules specified
- HTTP status codes documented

---

**Last Updated:** January 2024  
**Status:** Production Ready  
**Maintained By:** Arul
