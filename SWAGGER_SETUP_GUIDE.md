# Swagger Integration Guide

## What's Been Added

### 1. Swagger Dependencies
Added **springdoc-openapi-starter-webmvc-ui** to `pom.xml`:
```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.1.0</version>
</dependency>
```

### 2. Swagger Configuration
Created `SwaggerConfig.java` in `src/main/java/com/smartgrocery/config/`:
- Provides OpenAPI 3.0 documentation
- Includes project metadata (title, description, version, contact info)
- License information

### 3. REST API Controllers
Created 6 new REST API controllers with comprehensive Swagger annotations:

#### API Controllers Created:
1. **CustomerApiController** (`/api/v1/customer`)
   - Get products
   - Manage shopping cart
   - Place orders
   - Make payments

2. **ProductApiController** (`/api/v1/products`)
   - Browse products
   - Search functionality

3. **SupplierApiController** (`/api/v1/supplier`)
   - Submit products
   - View submissions
   - Payment history

4. **AdminApiController** (`/api/v1/admin`)
   - Manage supplier products
   - Approve/reject submissions
   - Process payments
   - Assign delivery agents
   - View stock alerts

5. **InventoryApiController** (`/api/v1/inventory`)
   - Manage warehouse stock
   - View pending orders
   - Confirm receipts

6. **DeliveryApiController** (`/api/v1/delivery`)
   - View assignments
   - Mark deliveries as completed

7. **AuthApiController** (`/api/v1/auth`)
   - Register users
   - Health check

### 4. Enhanced DTOs with Swagger Annotations
Updated request and response DTOs with `@Schema` annotations:

**Request DTOs:**
- `RegisterRequest` - User registration
- `CartItemRequest` - Add to cart
- `OrderRequest` - Place order
- `PaymentRequest` - Process payment
- `SupplierProductRequest` - Submit product

**Response DTOs:**
- `ApiResponse` - Standard response wrapper
- `ProductResponse` - Product details
- `OrderResponse` - Order information with items

Each field includes:
- Description
- Example values
- Validation constraints
- Format specifications

## How to Access Swagger

### 1. Interactive Swagger UI
```
http://localhost:8080/swagger-ui.html
```
Features:
- Try API endpoints directly
- View all available operations
- See request/response schemas
- Automatic validation

### 2. OpenAPI JSON
```
http://localhost:8080/v3/api-docs
```
Features:
- Complete OpenAPI specification
- Machine-readable format
- For API documentation tools

### 3. OpenAPI YAML
```
http://localhost:8080/v3/api-docs.yaml
```

## Accessing in Presentation

### For Internship Presentation:
1. **Start the application:**
   ```bash
   cd c:\Users\2471790\Project_SGIM\Java_arul\smart-grocery-management
   mvn spring-boot:run
   ```

2. **Open Swagger UI:**
   - Go to `http://localhost:8080/swagger-ui.html`
   - Show all API endpoints organized by tags:
     - Authentication
     - Product Catalog
     - Customer Operations
     - Supplier Operations
     - Admin Operations
     - Inventory Management
     - Delivery Management

3. **Demonstrate:**
   - Click on each endpoint to expand
   - Show request/response schemas
   - Try executing API calls
   - Show successful responses and error messages

### Screenshots to Take:
1. Swagger UI home page showing all endpoints
2. Expanded customer endpoint showing cart operations
3. Expanded order endpoint with request body schema
4. Successful API call with response data
5. Product catalog endpoint showing search capability

## API Organization

APIs are organized by feature tags for easy navigation:

| Tag | Endpoints | Role |
|-----|-----------|------|
| Authentication | Register, Health | Any |
| Product Catalog | Get products, Search | Any |
| Customer Operations | Cart, Orders, Payment | Customer |
| Supplier Operations | Submit, Payments | Supplier |
| Admin Operations | Approve, Pay, Assign | Admin |
| Inventory Management | Stock, Orders, Receipt | Inventory Manager |
| Delivery Management | Assignments, Complete | Delivery Agent |

## Key Features Demonstrated

### 1. Complete API Documentation
- 40+ endpoints documented
- Clear operation summaries
- Detailed descriptions
- Request/response examples

### 2. Data Schemas
All DTOs have full schema documentation:
- Field descriptions
- Data types
- Validation rules
- Example values
- Required/optional fields

### 3. Role-Based Access
- Different endpoints for different user roles
- Clear authentication requirements
- Proper HTTP status codes

### 4. Professional Documentation
- Contact information
- Version tracking
- License information
- Comprehensive descriptions

## Testing the Swagger APIs

### Test Workflow:
1. Register a new user
   - POST `/api/v1/auth/register`
   - Use role: `CUSTOMER`

2. View products
   - GET `/api/v1/products`
   - Try search functionality

3. Add to cart
   - POST `/api/v1/customer/cart/add`
   - Provide product ID and quantity

4. Place order
   - POST `/api/v1/customer/orders`
   - Provide delivery information

5. Make payment
   - POST `/api/v1/customer/orders/{id}/payment`
   - Provide payment method

## Configuration

### application.properties
Add these properties to customize Swagger (optional):

```properties
# Swagger/OpenAPI Configuration
springdoc.api-docs.path=/v3/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.enabled=true
springdoc.swagger-ui.operationsSorter=method
springdoc.swagger-ui.tagsSorter=alpha
```

### Disable Swagger in Production (optional)
```properties
springdoc.swagger-ui.enabled=false
```

## Benefits

1. **For Interns:**
   - Professional API documentation
   - Easy-to-use interface
   - Impress in presentations
   - Ready for integration

2. **For Development:**
   - Rapid API testing
   - Clear contract definitions
   - Automatic validation
   - Easy debugging

3. **For Integration:**
   - Machine-readable specs
   - Client code generation
   - API discovery
   - Documentation sync

## Files Modified/Created

### New Files:
- `src/main/java/com/smartgrocery/config/SwaggerConfig.java`
- `src/main/java/com/smartgrocery/controller/api/CustomerApiController.java`
- `src/main/java/com/smartgrocery/controller/api/ProductApiController.java`
- `src/main/java/com/smartgrocery/controller/api/SupplierApiController.java`
- `src/main/java/com/smartgrocery/controller/api/AdminApiController.java`
- `src/main/java/com/smartgrocery/controller/api/InventoryApiController.java`
- `src/main/java/com/smartgrocery/controller/api/DeliveryApiController.java`
- `src/main/java/com/smartgrocery/controller/api/AuthApiController.java`

### Modified Files:
- `pom.xml` - Added Swagger dependency
- `src/main/java/com/smartgrocery/dto/request/RegisterRequest.java`
- `src/main/java/com/smartgrocery/dto/request/CartItemRequest.java`
- `src/main/java/com/smartgrocery/dto/request/OrderRequest.java`
- `src/main/java/com/smartgrocery/dto/request/PaymentRequest.java`
- `src/main/java/com/smartgrocery/dto/request/SupplierProductRequest.java`
- `src/main/java/com/smartgrocery/dto/response/ApiResponse.java`
- `src/main/java/com/smartgrocery/dto/response/ProductResponse.java`
- `src/main/java/com/smartgrocery/dto/response/OrderResponse.java`

## Next Steps

1. Build the project:
   ```bash
   mvn clean install
   ```

2. Run the application:
   ```bash
   mvn spring-boot:run
   ```

3. Open Swagger UI in browser:
   ```
   http://localhost:8080/swagger-ui.html
   ```

4. Test endpoints and prepare presentation!

## Support

For Swagger documentation:
- Official: https://springdoc.org/
- Springdoc OpenAPI: https://github.com/springdoc/springdoc-openapi
- OpenAPI 3.0 Spec: https://swagger.io/specification/

---

**Version:** 1.0.0  
**Last Updated:** January 2024  
**Status:** Production Ready
