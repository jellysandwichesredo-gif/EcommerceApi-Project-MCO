# ECommerceApi - Testing & Integration Guide

## Overview
This document provides step-by-step instructions to set up, configure, and test the full-stack e-commerce application with database persistence and frontend integration.

---

## Prerequisites
- **Java 17+** installed
- **MySQL Server 8.0+** installed and running
- **Maven 3.6+** installed
- **Node.js** (for running a local HTTP server to serve frontend)
- **Git** for version control
- **Postman** (optional, for API testing)
- **Browser with DevTools** for frontend debugging

---

## Part 1: Database Setup

### Step 1.1: Create MySQL Database
Open a terminal and connect to MySQL:

```bash
mysql -u root -p
```

Run the database setup script:

```sql
CREATE DATABASE IF NOT EXISTS ecommerce_db;
```

Verify the database was created:

```sql
SHOW DATABASES;
```

### Step 1.2: Configure Database Connection
Update `src/main/resources/application.properties` if needed:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce_db
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD_HERE
```

**Note**: If you set up a different user, update the credentials accordingly.

---

## Part 2: Backend Setup & Startup

### Step 2.1: Clean and Build Project
```bash
cd path/to/EcommerceApi
mvn clean
mvn compile
```

### Step 2.2: Start Spring Boot Application
```bash
mvn spring-boot:run
```

Or use Maven directly:

```bash
mvn clean spring-boot:run
```

**Expected Console Output:**
```
Started EcommerceApiApplication in X.XXX seconds
```

### Step 2.3: Verify Backend is Running
Open your browser and navigate to:
```
http://localhost:8080/api/v1/products
```

You should see a JSON response with an array of products (empty initially, or populated with sample data).

---

## Part 3: Frontend Setup & Testing

### Step 3.1: Serve Frontend on Port 5500
Navigate to the project root directory and start a local HTTP server.

**Option A: Using Python 3**
```bash
python -m http.server 5500 --directory src/main/resources/static
```

**Option B: Using Node.js (http-server)**
```bash
npm install -g http-server
http-server src/main/resources/static -p 5500
```

**Option C: Using VS Code Live Server Extension**
- Install the "Live Server" extension in VS Code
- Right-click on `src/main/resources/templates/index.html`
- Select "Open with Live Server" (default port 5500)

### Step 3.2: Access Frontend
Open your browser and navigate to:
```
http://localhost:5500
```

or (if using Live Server on a template file):
```
http://localhost:5500/templates/index.html
```

---

## Part 4: Verify Full Integration

### Step 4.1: Check Browser Console for Fetch
1. Open the page at `http://localhost:5500`
2. Open DevTools (F12 or Right-click → Inspect)
3. Go to the **Console** tab
4. You should see console logs:
   - `"Application initialized"`
   - `"Fetching products from API..."`
   - `"Successfully fetched products: [...]"`
5. Check the **Network** tab to see the XHR/Fetch request to `http://localhost:8080/api/v1/products`

### Step 4.2: Verify Products Display
- Products should render on the page in a grid layout
- Each product card should show: name, description, price, category, stock status
- Responsive design should work on mobile/tablet/desktop views

### Step 4.3: Test Filters
1. Select a category from the dropdown (e.g., "Electronics")
2. Click "Apply Filters"
3. Products should filter to show only that category
4. Click "Reset" to show all products again

---

## Part 5: API Testing with Postman

### Step 5.1: Test GET All Products
- **Method**: GET
- **URL**: `http://localhost:8080/api/v1/products`
- **Expected Response**: 200 OK with JSON array of products

### Step 5.2: Test GET Product by ID
- **Method**: GET
- **URL**: `http://localhost:8080/api/v1/products/1`
- **Expected Response**: 200 OK with single product JSON

### Step 5.3: Test CREATE Product
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/products`
- **Headers**: `Content-Type: application/json`
- **Body** (JSON):
  ```json
  {
      "name": "Test Product",
      "description": "A test product",
      "price": 99.99,
      "category": {
          "id": 1,
          "name": "Electronics"
      },
      "stockQuantity": 5,
      "imageUrl": "https://example.com/image.jpg"
  }
  ```
- **Expected Response**: 201 Created with product details and generated ID

### Step 5.4: Test UPDATE Product
- **Method**: PUT
- **URL**: `http://localhost:8080/api/v1/products/1`
- **Headers**: `Content-Type: application/json`
- **Body**: Same as CREATE (or partial fields)
- **Expected Response**: 200 OK with updated product

### Step 5.5: Test PATCH (Partial Update)
- **Method**: PATCH
- **URL**: `http://localhost:8080/api/v1/products/1`
- **Headers**: `Content-Type: application/json`
- **Body** (JSON):
  ```json
  {
      "price": 149.99,
      "stockQuantity": 3
  }
  ```
- **Expected Response**: 200 OK with partially updated product

### Step 5.6: Test DELETE Product
- **Method**: DELETE
- **URL**: `http://localhost:8080/api/v1/products/1`
- **Expected Response**: 204 No Content

### Step 5.7: Test Filter by Category
- **Method**: GET
- **URL**: `http://localhost:8080/api/v1/products/filter?filterType=category&filterValue=Electronics`
- **Expected Response**: 200 OK with filtered products

### Step 5.8: Test Price Range Filter
- **Method**: GET
- **URL**: `http://localhost:8080/api/v1/products/filter?filterType=price_between&filterValue=50,200`
- **Expected Response**: 200 OK with products in price range

---

## Part 6: Verify Data Persistence

### Step 6.1: Restart Backend and Confirm Data
1. Create/add a product via Postman
2. Stop the backend (Ctrl+C in terminal)
3. Restart the backend (`mvn spring-boot:run`)
4. Fetch products again via GET request or frontend
5. **Verify**: The product you added should still exist in the database

### Step 6.2: Check Database Directly
Connect to MySQL and verify tables:

```sql
USE ecommerce_db;
SHOW TABLES;
SELECT * FROM categories;
SELECT * FROM products;
SELECT * FROM orders;
SELECT * FROM order_items;
```

---

## Part 7: Troubleshooting

### Issue: CORS Error in Browser Console
**Error**: `Access to XMLHttpRequest at 'http://localhost:8080/api/v1/products' from origin 'http://localhost:5500' has been blocked by CORS policy`

**Solution**:
1. Verify CORS is configured in `WebConfig.java`
2. Check that allowed origin is exactly `http://localhost:5500`
3. Verify the backend is running on port 8080
4. Clear browser cache and restart frontend server

### Issue: 404 Not Found for /api/v1/products
**Error**: `GET http://localhost:8080/api/v1/products 404 Not Found`

**Solution**:
1. Verify backend is running (`mvn spring-boot:run`)
2. Check that the port is 8080 (not changed in `application.properties`)
3. Verify ProductController exists and has `/api/v1/products` mapping
4. Check server logs for any errors

### Issue: Database Connection Refused
**Error**: `Connection refused` or `Unknown database 'ecommerce_db'`

**Solution**:
1. Verify MySQL is running (`mysql -u root -p` should work)
2. Verify database exists: `SHOW DATABASES;` should list `ecommerce_db`
3. Check credentials in `application.properties`
4. Ensure port 3306 is correct for MySQL

### Issue: No Sample Data on First Run
**Error**: Products list is empty on first load

**Solution**:
1. This might be expected if no data was seeded
2. Create test data via Postman POST request
3. Check `DataInitializerConfig.java` is being executed (look for console logs)
4. Manually insert sample data using the SQL script

### Issue: Responsive Design Not Working
**Solution**:
1. Verify `style.css` is loaded (check Network tab in DevTools)
2. Check @media queries for mobile (max-width: 480px) and tablet (max-width: 768px)
3. Use browser DevTools device emulation to test different screen sizes
4. Clear browser cache

---

## Part 8: Screenshots & Documentation

Take the following screenshots for final submission:

### Required Screenshot 1: Database Schema
1. Open MySQL Workbench or DBeaver
2. Connect to `ecommerce_db`
3. Show the tables: categories, products, orders, order_items
4. Show a few rows of populated data
5. Screenshot and save as `database_schema.png`

### Required Screenshot 2: Successful Fetch Response
1. Open browser on frontend (http://localhost:5500)
2. Open DevTools (F12)
3. Go to Console tab
4. Show the log message: `"Successfully fetched products: [...]"`
5. Alternative: Show Network tab with successful XHR request and response
6. Screenshot and save as `fetch_response.png`

### Required Screenshot 3: Frontend Product Grid
1. Show the main page with products displayed
2. Show responsive design on different screen sizes
3. Screenshot and save as `frontend_grid.png`

---

## Part 9: Performance & Best Practices

### Database Indexing
- Ensure `id` fields are indexed (primary keys are automatic)
- Consider indexing `category_id` in products table for faster joins
- Consider indexing `name` fields for search operations

### Caching
- Products list could be cached on the frontend if it doesn't change frequently
- Consider implementing HTTP caching headers on backend

### Error Handling
- All database errors are handled by `GlobalExceptionHandler`
- Frontend has try...catch blocks with specific error messages
- Both logs errors to console for debugging

### Security
- Input validation is performed on Product entity with annotations
- HTML escaping is implemented in frontend to prevent XSS attacks
- CORS is configured to accept only specific origins

---

## Next Steps
1. Complete all integration tests
2. Take required screenshots
3. Update README.md with schema and screenshots
4. Merge `feat:db-integration` branch into `main`
5. Push to GitHub

---

## Support
For issues or questions:
1. Check console logs (both browser and backend)
2. Verify all services are running (MySQL, Spring Boot, frontend server)
3. Review error messages in `GlobalExceptionHandler`
4. Ensure all configuration in `application.properties` is correct

