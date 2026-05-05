package com.ws101.castante.EcommerceApi.service;

import com.ws101.castante.EcommerceApi.exception.ProductNotFoundException;
import com.ws101.castante.EcommerceApi.model.Product;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class for product-related business logic.
 *
 * This class stores products in memory using a {@code List<Product>} collection
 * and provides CRUD operations plus filtering support.
 */
@Service
public class ProductService {

    private final List<Product> productList = new ArrayList<>();
    private long nextId = 1L;

    @PostConstruct
    private void initializeSampleProducts() {
        productList.add(new Product(generateId(), "Laptop", "High-performance laptop for work and gaming", 1299.99, "Electronics", 10, "https://example.com/images/laptop.png"));
        productList.add(new Product(generateId(), "Wireless Mouse", "Ergonomic wireless mouse with long battery life", 29.99, "Electronics", 35, "https://example.com/images/mouse.png"));
        productList.add(new Product(generateId(), "Smartphone", "Latest generation smartphone with 128GB storage", 799.99, "Electronics", 18, "https://example.com/images/smartphone.png"));
        productList.add(new Product(generateId(), "Running Shoes", "Lightweight running shoes for everyday training", 64.50, "Sportswear", 24, "https://example.com/images/shoes.png"));
        productList.add(new Product(generateId(), "Coffee Maker", "Programmable coffee maker with 12-cup capacity", 49.95, "Home Appliances", 12, "https://example.com/images/coffeemaker.png"));
        productList.add(new Product(generateId(), "Backpack", "Durable travel backpack with laptop compartment", 39.99, "Accessories", 27, "https://example.com/images/backpack.png"));
        productList.add(new Product(generateId(), "Yoga Mat", "Non-slip yoga mat for home workouts", 22.00, "Fitness", 40, "https://example.com/images/yogamat.png"));
        productList.add(new Product(generateId(), "Bluetooth Speaker", "Portable Bluetooth speaker with rich bass", 54.99, "Electronics", 15, "https://example.com/images/speaker.png"));
        productList.add(new Product(generateId(), "Desk Lamp", "LED desk lamp with adjustable brightness", 19.99, "Home", 28, "https://example.com/images/desklamp.png"));
        productList.add(new Product(generateId(), "Water Bottle", "Insulated stainless steel water bottle", 18.25, "Accessories", 50, "https://example.com/images/waterbottle.png"));
    }

    /**
     * Returns all products stored in memory.
     *
     * @return a list of all available products
     */
    public List<Product> getAllProducts() {
        return Collections.unmodifiableList(new ArrayList<>(productList));
    }

    /**
     * Finds a product by its unique identifier.
     *
     * @param id the product identifier
     * @return the matching product
     * @throws ProductNotFoundException if no product exists with the given id
     */
    public Product getProductById(Long id) {
        return productList.stream()
                .filter(product -> Objects.equals(product.getId(), id))
                .findFirst()
                .orElseThrow(() -> new ProductNotFoundException("Product with id " + id + " not found."));
    }

    /**
     * Creates a new product and assigns a unique identifier.
     *
     * @param product the product to create
     * @return the created product with an assigned id
     */
    public Product createProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product payload is required.");
        }
        Product newProduct = new Product(generateId(), product.getName(), product.getDescription(), product.getPrice(), product.getCategory(), product.getStockQuantity(), product.getImageUrl());
        productList.add(newProduct);
        return newProduct;
    }

    /**
     * Replaces an existing product with new data.
     *
     * @param id      the id of the product to replace
     * @param product the replacement product payload
     * @return the updated product
     * @throws ProductNotFoundException if the product cannot be found
     */
    public Product updateProduct(Long id, Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product payload is required.");
        }

        Product existingProduct = getProductById(id);
        existingProduct.setName(product.getName());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setCategory(product.getCategory());
        existingProduct.setStockQuantity(product.getStockQuantity());
        existingProduct.setImageUrl(product.getImageUrl());
        return existingProduct;
    }

    /**
     * Partially updates product fields.
     *
     * @param id      the id of the product to update
     * @param updates a map of field names to new values
     * @return the updated product
     * @throws ProductNotFoundException if the product cannot be found
     * @throws IllegalArgumentException if any update value is invalid
     */
    public Product partialUpdateProduct(Long id, Map<String, Object> updates) {
        Product product = getProductById(id);
        if (updates == null || updates.isEmpty()) {
            throw new IllegalArgumentException("At least one field must be provided for patch update.");
        }

        updates.forEach((field, value) -> {
            switch (field) {
                case "name" -> {
                    String nameValue = asString(value);
                    if (nameValue.isBlank()) {
                        throw new IllegalArgumentException("Product name cannot be blank.");
                    }
                    product.setName(nameValue);
                }
                case "description" -> product.setDescription(asString(value));
                case "price" -> product.setPrice(asDouble(value));
                case "category" -> {
                    String categoryValue = asString(value);
                    if (categoryValue.isBlank()) {
                        throw new IllegalArgumentException("Category cannot be blank.");
                    }
                    product.setCategory(categoryValue);
                }
                case "stockQuantity" -> product.setStockQuantity(asInteger(value));
                case "imageUrl" -> product.setImageUrl(asString(value));
                default -> throw new IllegalArgumentException("Unknown product field: " + field);
            }
        });
        return product;
    }

    /**
     * Deletes a product by its identifier.
     *
     * @param id the id of the product to delete
     * @throws ProductNotFoundException if the product cannot be found
     */
    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        productList.remove(product);
    }

    /**
     * Filters products by search criteria.
     *
     * @param filterType  the type of filter (name, category, price)
     * @param filterValue the filter value
     * @return matching products or all products when no filter is provided
     */
    public List<Product> filterProducts(String filterType, String filterValue) {
        if (filterType == null || filterType.isBlank() || filterValue == null || filterValue.isBlank()) {
            return getAllProducts();
        }

        return productList.stream()
                .filter(product -> switch (filterType.toLowerCase()) {
                    case "category" -> product.getCategory() != null && product.getCategory().equalsIgnoreCase(filterValue);
                    case "name" -> product.getName() != null && product.getName().toLowerCase().contains(filterValue.toLowerCase());
                    case "price" -> product.getPrice() != null && Objects.equals(product.getPrice(), parseDouble(filterValue));
                    case "price_less_than" -> product.getPrice() != null && product.getPrice() < parseDouble(filterValue);
                    case "price_greater_than" -> product.getPrice() != null && product.getPrice() > parseDouble(filterValue);
                    default -> false;
                })
                .collect(Collectors.toList());
    }

    private synchronized long generateId() {
        return nextId++;
    }

    private String asString(Object value) {
        if (value == null) {
            return null;
        }
        return value.toString().trim();
    }

    private Double asDouble(Object value) {
        if (value instanceof Number number) {
            double converted = number.doubleValue();
            if (converted <= 0) {
                throw new IllegalArgumentException("Price must be greater than 0.");
            }
            return converted;
        }
        try {
            double converted = Double.parseDouble(value.toString());
            if (converted <= 0) {
                throw new IllegalArgumentException("Price must be greater than 0.");
            }
            return converted;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Price must be a valid number.");
        }
    }

    private Integer asInteger(Object value) {
        if (value instanceof Number number) {
            int converted = number.intValue();
            if (converted < 0) {
                throw new IllegalArgumentException("Stock quantity must be non-negative.");
            }
            return converted;
        }
        try {
            int converted = Integer.parseInt(value.toString());
            if (converted < 0) {
                throw new IllegalArgumentException("Stock quantity must be non-negative.");
            }
            return converted;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Stock quantity must be a valid integer.");
        }
    }

    private Double parseDouble(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Filter value for price must be a valid number.");
        }
    }
}
