package com.klemen.licomerce.service;

import com.klemen.licomerce.model.Product;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * In-memory product store using a ConcurrentHashMap.
 *
 * ConcurrentHashMap  — thread-safe Map, safe for concurrent web requests.
 * AtomicLong         — thread-safe counter for generating unique IDs.
 * @PostConstruct     — runs once after Spring creates this bean; used to seed sample data.
 *
 * When we add a database later, we will replace this class with a JPA repository.
 */
@Service
public class ProductService {

    private final Map<Long, Product> store = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    // -------------------------------------------------------------------------
    // Sample data — remove this once you have real products
    // -------------------------------------------------------------------------
    @PostConstruct
    public void seedSampleData() {
        Product laptop = new Product();
        laptop.setName("Wireless Headphones");
        laptop.setDescription("Premium noise-cancelling headphones with 30-hour battery life and comfortable over-ear design.");
        laptop.setPrice(new BigDecimal("89.99"));
        laptop.setInStock(true);
        save(laptop);

        Product shirt = new Product();
        shirt.setName("Classic T-Shirt");
        shirt.setDescription("100% organic cotton t-shirt, soft and breathable. Available in sizes S–XXL.");
        shirt.setPrice(new BigDecimal("19.99"));
        shirt.setInStock(true);
        save(shirt);

        Product book = new Product();
        book.setName("Spring Boot in Practice");
        book.setDescription("Hands-on guide covering Spring Boot 3, REST APIs, security and testing with real-world examples.");
        book.setPrice(new BigDecimal("44.99"));
        book.setInStock(true);
        save(book);
    }

    // -------------------------------------------------------------------------
    // CRUD operations
    // -------------------------------------------------------------------------

    public List<Product> findAll() {
        return new ArrayList<>(store.values());
    }

    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    /**
     * Save a new product (assigns an ID) or update an existing one (keeps its ID).
     */
    public Product save(Product product) {
        if (product.getId() == null) {
            product.setId(idCounter.getAndIncrement());
        }
        store.put(product.getId(), product);
        return product;
    }

    public void delete(Long id) {
        store.remove(id);
    }

    /** Returns the most recently added in-stock products, sorted by ID descending. */
    public List<Product> findRecent(int limit) {
        return store.values().stream()
                .filter(p -> p.isInStock())
                .sorted(Comparator.comparingLong(Product::getId).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }
}
