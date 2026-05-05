# EcommerceApi

## Project Overview

This Spring Boot application provides a RESTful product catalog API for an e-commerce backend. It uses in-memory storage with a `List<Product>` and supports full CRUD operations, filtering, validation, and consistent error responses.

## Setup Instructions

1. Open the project in your IDE.
2. Run from the root folder using Maven wrapper:
   ```bash
   ./mvnw spring-boot:run
   ```
3. The application starts on `http://localhost:8080`.

## API Endpoints

Base path: `/api/v1/products`

### GET /api/v1/products

- Description: Retrieve all products.
- Response: `200 OK`
- Example:
  ```json
  [
    {
      "id": 1,
      "name": "Laptop",
      "description": "High-performance laptop for work and gaming",
      "price": 1299.99,
      "category": "Electronics",
      "stockQuantity": 10,
      "imageUrl": "https://example.com/images/laptop.png"
    }
  ]
  ```

### GET /api/v1/products/{id}

- Description: Retrieve a product by id.
- Response: `200 OK` or `404 Not Found`

### GET /api/v1/products/filter?filterType={filterType}&filterValue={filterValue}

- Description: Filter products by criteria.
- Supported `filterType` values: `category`, `name`, `price`, `price_less_than`, `price_greater_than`.
- Response: `200 OK`

### POST /api/v1/products

- Description: Create a new product.
- Request body: JSON object with `name`, `description`, `price`, `category`, `stockQuantity`, `imageUrl`.
- Response: `201 Created`
- Validation: `name` required, minimum length 3; `price` must be > 0; `category` required; `stockQuantity` non-negative.

### PUT /api/v1/products/{id}

- Description: Replace an existing product.
- Request body: all product fields.
- Response: `200 OK`

### PATCH /api/v1/products/{id}

- Description: Partially update a product.
- Request body: one or more fields to update.
- Response: `200 OK`

### DELETE /api/v1/products/{id}

- Description: Delete a product by id.
- Response: `204 No Content`

## Error Response Format

For invalid input or not found errors, the API returns a JSON error body with:

- `timestamp`
- `status`
- `error`
- `message`
- `path`

## Limitations

- Products are stored in memory only and are reset when the application restarts.
- There is no database persistence.
