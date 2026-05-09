# ECommerceApi - Full-Stack E-Commerce Application

**Laboratory 8**: Database Integration and Consuming RESTful Web Services with Fetch API

## Overview

ECommerceApi is a modern, full-stack e-commerce application that demonstrates the transition from in-memory storage to a persistent relational database using **Spring Data JPA and Hibernate**. The frontend is built with vanilla JavaScript using the **Fetch API** to dynamically consume backend endpoints with proper error handling and responsive design.

### Key Features

- ✅ **Persistent MySQL Database** - All product data is stored and survives server restarts
- ✅ **Spring Data JPA** - Repository pattern for clean database abstractions
- ✅ **Entity Relationships** - One-to-Many (Category→Product, Order→OrderItem)
- ✅ **RESTful API** - Full CRUD operations with proper HTTP status codes
- ✅ **Fetch API Integration** - Dynamic frontend that consumes live backend endpoints
- ✅ **Global Error Handling** - Consistent JSON error responses for all exceptions
- ✅ **CORS Configuration** - Frontend-backend communication across different ports
- ✅ **Responsive Design** - Works seamlessly on mobile, tablet, and desktop
- ✅ **Data Validation** - Bean validation with detailed error messages
- ✅ **XSS Protection** - HTML escaping in frontend templates

---

## Database Schema

### Entity Relationship Diagram

```
┌──────────────────┐
│   Categories     │
├──────────────────┤
│ id (PK)          │
│ name (UNIQUE)    │
└────────┬─────────┘
         │ (1)
         │ One-to-Many
         │
         │ (*)
         ▼
┌──────────────────┐
│    Products      │
├──────────────────┤
│ id (PK)          │
│ name             │
│ description      │
│ price            │
│ category_id (FK) │◄─────► Categories.id
│ stockQuantity    │
│ imageUrl         │
└────────┬─────────┘
         │ (*)
         │ Many-to-One
         │
         │ (1)
         │
    ┌────┴────────┐
    │             │
    ▼ (*)         ▼ (*)
┌────────────────┐  ┌──────────────┐
│ OrderItems     │  │   Orders     │
├────────────────┤  ├──────────────┤
│ id (PK)        │  │ id (PK)      │
│ order_id (FK)  │─►│ orderId      │
│ product_id(FK) │  │ customerName │
│ quantity       │  │ orderDate    │
│ unitPrice      │  │ totalPrice   │
│ subtotal       │  │ status       │
└────────────────┘  └──────────────┘
```

### Database Tables

#### 1. **categories** Table
```sql
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    CONSTRAINT fk_products_category 
        FOREIGN KEY (id) REFERENCES products(category_id)
);
```
- **Columns**: `id`, `name`
- **Relationships**: One-to-Many with Products

#### 2. **products** Table
```sql
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    category_id BIGINT NOT NULL,
    stock_quantity INT NOT NULL,
    image_url VARCHAR(255),
    CONSTRAINT fk_products_category 
        FOREIGN KEY (category_id) REFERENCES categories(id)
);
```
- **Columns**: `id`, `name`, `description`, `price`, `category_id`, `stock_quantity`, `image_url`
- **Relationships**: Many-to-One with Categories, One-to-Many with OrderItems

#### 3. **orders** Table
```sql
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id VARCHAR(50) NOT NULL UNIQUE,
    customer_name VARCHAR(100) NOT NULL,
    order_date TIMESTAMP NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    status VARCHAR(50) NOT NULL,
    CONSTRAINT fk_order_items_order 
        FOREIGN KEY (id) REFERENCES order_items(order_id)
);
```
- **Columns**: `id`, `order_id`, `customer_name`, `order_date`, `total_price`, `status`
- **Relationships**: One-to-Many with OrderItems

#### 4. **order_items** Table
```sql
CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_order_items_order 
        FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_order_items_product 
        FOREIGN KEY (product_id) REFERENCES products(id)
);
```
- **Columns**: `id`, `order_id`, `product_id`, `quantity`, `unit_price`, `subtotal`
- **Relationships**: Many-to-One with Orders, Many-to-One with Products

---

## API Endpoints

All endpoints are prefixed with `/api/v1/products`

### Product Management

| Method | Endpoint | Description | Status Codes |
|--------|----------|-------------|--------------|
| GET | `/` | Retrieve all products | 200 OK |
| GET | `/{id}` | Retrieve a specific product | 200 OK, 404 Not Found |
| POST | `/` | Create a new product | 201 Created, 400 Bad Request |
| PUT | `/{id}` | Replace a product completely | 200 OK, 404 Not Found |
| PATCH | `/{id}` | Partially update a product | 200 OK, 404 Not Found |
| DELETE | `/{id}` | Delete a product | 204 No Content, 404 Not Found |

### Filtering

| Method | Endpoint | Query Parameters | Example |
|--------|----------|-----------------|---------|
| GET | `/filter` | `filterType`, `filterValue` | `/filter?filterType=category&filterValue=Electronics` |

**Filter Types**:
- `category` - Filter by category name
- `price_between` - Filter by price range (format: `minPrice,maxPrice`)
- `price_less_than` - Filter products under a price
- `price_greater_than` - Filter products over a price

### Response Formats

#### Success Response (200 OK)
```json
{
    "id": 1,
    "name": "Laptop",
    "description": "High-performance laptop for work and gaming",
    "price": 1299.99,
    "category": {
        "id": 1,
        "name": "Electronics"
    },
    "stockQuantity": 10,
    "imageUrl": "https://example.com/images/laptop.png"
}
```

#### Error Response (400/404/500)
```json
{
    "timestamp": "2026-05-09T15:30:45.123456",
    "status": 404,
    "error": "Not Found",
    "message": "Product with id 999 not found.",
    "path": "/api/v1/products/999"
}
```

---

## Project Structure

```
EcommerceApi/
├── src/
│   ├── main/
│   │   ├── java/com/ws101/castante/EcommerceApi/
│   │   │   ├── EcommerceApiApplication.java          (Spring Boot entry point)
│   │   │   ├── config/
│   │   │   │   ├── WebConfig.java                    (CORS configuration)
│   │   │   │   └── DataInitializerConfig.java        (Sample data seeding)
│   │   │   ├── controller/
│   │   │   │   └── ProductController.java            (REST endpoints)
│   │   │   ├── model/
│   │   │   │   ├── Product.java                      (JPA entity)
│   │   │   │   ├── Category.java                     (JPA entity)
│   │   │   │   ├── Order.java                        (JPA entity)
│   │   │   │   └── OrderItem.java                    (JPA entity)
│   │   │   ├── repository/
│   │   │   │   ├── ProductRepository.java            (Spring Data JPA)
│   │   │   │   ├── CategoryRepository.java           (Spring Data JPA)
│   │   │   │   └── OrderRepository.java              (Spring Data JPA)
│   │   │   ├── service/
│   │   │   │   └── ProductService.java               (Business logic)
│   │   │   └── exception/
│   │   │       ├── GlobalExceptionHandler.java       (Error handling)
│   │   │       ├── ApiErrorResponse.java             (Error DTO)
│   │   │       └── ProductNotFoundException.java     (Custom exception)
│   │   ├── resources/
│   │   │   ├── application.properties                (Database & JPA config)
│   │   │   ├── templates/
│   │   │   │   └── index.html                        (Frontend HTML)
│   │   │   └── static/
│   │   │       ├── css/
│   │   │       │   └── style.css                     (Responsive styles)
│   │   │       └── js/
│   │   │           └── app.js                        (Fetch API logic)
│   └── test/
│       └── java/.../EcommerceApiApplicationTests.java (Unit tests)
├── pom.xml                                            (Maven dependencies)
├── db_setup.sql                                       (Database initialization)
├── TESTING_GUIDE.md                                   (Testing instructions)
├── README.md                                          (This file)
└── .git/                                              (Git repository)
```

---

## Technology Stack

### Backend
- **Java 17** - Programming language
- **Spring Boot 4.0.6** - Framework
- **Spring Data JPA** - ORM abstraction
- **Hibernate 6** - ORM implementation
- **MySQL 8** - Relational database
- **Lombok** - Boilerplate reduction
- **Maven** - Build tool

### Frontend
- **HTML5** - Markup
- **CSS3** - Styling (with media queries for responsiveness)
- **Vanilla JavaScript (ES6+)** - Logic and Fetch API
- **Fetch API** - Asynchronous HTTP requests

### Development Tools
- **Spring Boot DevTools** - Hot reload
- **Postman** - API testing
- **MySQL Workbench** - Database management
- **VS Code** - Code editor

---

## Setup & Installation

### Prerequisites
- Java 17 or higher
- MySQL Server 8.0+
- Maven 3.6+
- Node.js (for running a local web server, optional)

### Step 1: Clone or Navigate to Project
```bash
cd path/to/EcommerceApi
```

### Step 2: Create MySQL Database
```bash
mysql -u root -p < db_setup.sql
```

### Step 3: Update Database Credentials (Optional)
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce_db
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

### Step 4: Start Backend
```bash
mvn clean spring-boot:run
```

The application will:
1. Start on `http://localhost:8080`
2. Auto-create database tables (Hibernate)
3. Seed sample data (DataInitializerConfig)

### Step 5: Start Frontend
Open a new terminal and navigate to project root:

**Option A: Python 3**
```bash
python -m http.server 5500 --directory src/main/resources/static
```

**Option B: HTTP Server**
```bash
npm install -g http-server
http-server src/main/resources/static -p 5500
```

**Option C: VS Code Live Server**
- Right-click on `src/main/resources/templates/index.html`
- Select "Open with Live Server"

### Step 6: Access Application
Open browser: `http://localhost:5500`

---

## Running Tests

### Test API Endpoints
Use Postman or curl to test endpoints:

```bash
# Get all products
curl http://localhost:8080/api/v1/products

# Get product by ID
curl http://localhost:8080/api/v1/products/1

# Create product
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Test","price":99.99,"stockQuantity":5}'

# Filter by category
curl "http://localhost:8080/api/v1/products/filter?filterType=category&filterValue=Electronics"
```

### Test Data Persistence
1. Add a product via API
2. Restart backend (`mvn spring-boot:run`)
3. Verify product still exists (data persisted to database)

### Test Frontend
1. Open DevTools (F12)
2. Go to Console tab
3. Verify fetch logs and successful response
4. Go to Network tab
5. Verify XHR request to backend succeeds

---

## Code Quality & Documentation

### Backend Documentation
- All JPA entities have class-level Javadoc documenting their purpose and relationships
- All repository methods have Javadoc explaining their functionality
- Service layer methods are documented with parameter descriptions
- Exception handler methods have detailed Javadoc

**Example:**
```java
/**
 * Finds all products in a specific category by category name.
 * 
 * @param categoryName the name of the category
 * @return a list of products in the specified category
 */
List<Product> findByCategoryName(String categoryName);
```

### Frontend Documentation
- All JavaScript functions have JSDoc-style comments
- Try...catch blocks have explanations of error handling logic
- API calls are documented with expected behavior

**Example:**
```javascript
/**
 * Fetches products from the backend API using the Fetch API.
 * Implements comprehensive error handling with try...catch.
 * 
 * @returns {Promise<Array>} Array of product objects from the API
 * @throws {Error} If the API request fails or returns an error status
 */
async function fetchProducts() {
    try {
        // Try to fetch from API...
    } catch (error) {
        // Handle specific error types...
    }
}
```

---

## Features Implemented

### Backend Features
- ✅ JPA Entity with @Entity, @Table, @Id, @GeneratedValue annotations
- ✅ One-to-Many relationship (Category → Product)
- ✅ One-to-Many relationship (Order → OrderItem)
- ✅ Spring Data JPA repository with custom query methods
- ✅ Service layer using repositories (no in-memory ArrayList)
- ✅ Global exception handler for 404 and 400 errors
- ✅ Data validation using Jakarta validation annotations
- ✅ MySQL database with Hibernate auto-DDL

### Frontend Features
- ✅ Fetch API with async/await
- ✅ Try...catch error handling
- ✅ Response status validation (`response.ok`)
- ✅ Dynamic HTML rendering
- ✅ Empty state handling
- ✅ Filter functionality (category, price range)
- ✅ Responsive CSS media queries (mobile, tablet, desktop)
- ✅ XSS protection with HTML escaping
- ✅ Loading and error state indicators

### Integration Features
- ✅ CORS configuration for localhost:5500
- ✅ Data initializer for sample data
- ✅ Comprehensive error messages
- ✅ Database persistence verification
- ✅ Full-stack testing support

---

## Version History

| Version | Date | Changes |
|---------|------|---------|
| 2.0 | May 9, 2026 | Database integration, JPA entities, frontend Fetch API |
| 1.0 | Previous | In-memory storage, basic CRUD operations |

---

## Git Workflow

### Branch Structure
- `main` - Production-ready code
- `feat:db-integration` - Feature branch for database integration (merged into main)

### Commit History
```
iss1: Add CORS configuration to allow frontend communication
feat: Create frontend with Fetch API for dynamic product loading
feat: Add database exception handlers for graceful 404/400 responses
refactor: Replace in-memory ArrayList with JpaRepository in ProductService
feat: Add Repository layer with custom query methods
feat: Add JPA entities with Category-Product One-to-Many and Order-OrderItem One-to-Many relationships
chore: Add JPA and MySQL dependencies with database configuration
```

---

## Troubleshooting

### CORS Error
**Error**: `Access to XMLHttpRequest... blocked by CORS policy`
- **Solution**: Ensure WebConfig.java is loaded and localhost:5500 is in allowed origins

### Database Connection Error
**Error**: `Connection refused` or `Unknown database`
- **Solution**: Verify MySQL is running and database `ecommerce_db` exists

### 404 Not Found
**Error**: `/api/v1/products` returns 404
- **Solution**: Ensure Spring Boot is running on port 8080 and ProductController is registered

### Empty Products List
**Error**: No products display on frontend
- **Solution**: Check DataInitializerConfig is running (look for console logs) or manually insert data

See [TESTING_GUIDE.md](TESTING_GUIDE.md) for comprehensive troubleshooting steps.

---

## Future Enhancements

- [ ] Authentication & authorization (JWT tokens)
- [ ] Search functionality with full-text indexing
- [ ] Sorting and pagination
- [ ] Shopping cart management
- [ ] Order history tracking
- [ ] Product reviews and ratings
- [ ] Payment gateway integration
- [ ] Email notifications
- [ ] Admin dashboard
- [ ] Caching with Redis
- [ ] API rate limiting
- [ ] WebSocket for real-time notifications

---

## Author & Credits

**Developer**: Gabriel Castante  
**Course**: WST 101 - Web Services & Technology  
**Laboratory**: 8 - Database Integration and Fetch API  
**Date**: May 2026

---

## License

This project is provided for educational purposes as part of the WST 101 course curriculum.

---

## Support & Questions

For issues or questions:
1. Review [TESTING_GUIDE.md](TESTING_GUIDE.md) for detailed setup instructions
2. Check console logs (browser DevTools and backend terminal)
3. Verify all services are running (MySQL, Spring Boot, frontend server)
4. Review error messages in GlobalExceptionHandler response body

---

**Happy Coding! 🚀**
