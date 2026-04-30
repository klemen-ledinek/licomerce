# 02 — In-Memory Storage

We store products in a `ConcurrentHashMap` inside `ProductService`. No database is needed yet. This is great for learning and prototyping because you can run the app immediately with no setup.

---

## How it works

```java
@Service
public class ProductService {

    // The "database" — a thread-safe Map from ID → Product
    private final Map<Long, Product> store = new ConcurrentHashMap<>();

    // Thread-safe counter for generating unique IDs
    private final AtomicLong idCounter = new AtomicLong(1);
}
```

### Why `ConcurrentHashMap` instead of `HashMap`?

A web server handles multiple requests **simultaneously** (multi-threaded). If two requests both tried to modify a regular `HashMap` at the same time, the data could get corrupted. `ConcurrentHashMap` is designed to be safe for concurrent access.

### Why `AtomicLong` instead of a plain `long`?

Same reason — two threads calling `counter++` at the same time can skip numbers or collide. `AtomicLong.getAndIncrement()` is guaranteed to be atomic (indivisible).

---

## @PostConstruct — seeding sample data

```java
@PostConstruct          // ← Spring calls this ONCE, after the bean is created
public void seedSampleData() {
    Product p = new Product();
    p.setName("Wireless Headphones");
    // …
    save(p);
}
```

`@PostConstruct` is useful for:
- Loading sample/test data
- Reading config files
- Any one-time setup that needs Spring beans to already exist

---

## CRUD operations

```java
// READ all
public List<Product> findAll() {
    return new ArrayList<>(store.values());
}

// READ one
public Optional<Product> findById(Long id) {
    return Optional.ofNullable(store.get(id));  // null → empty Optional
}

// CREATE or UPDATE
public Product save(Product product) {
    if (product.getId() == null) {
        product.setId(idCounter.getAndIncrement());  // assign new ID
    }
    store.put(product.getId(), product);
    return product;
}

// DELETE
public void delete(Long id) {
    store.remove(id);
}
```

---

## Optional<T>

`Optional` is a wrapper that signals "this might not exist" without using `null`.

```java
Optional<Product> result = productService.findById(99L);

// Safe ways to use it:
result.orElseThrow(() -> new IllegalArgumentException("Not found"));  // throw if missing
result.orElse(defaultProduct);       // return default if missing
result.ifPresent(p -> System.out.println(p.getName()));  // run only if present
```

Using `Optional` instead of returning `null` forces callers to handle the "not found" case explicitly.

---

## findRecent — filtered, sorted query

The home page marquee shows only the most recent in-stock products. This is done entirely in Java since we have no database query language:

```java
public List<Product> findRecent(int limit) {
    return store.values().stream()
            .filter(p -> Boolean.TRUE.equals(p.getInStock()))  // skip out-of-stock
            .sorted(Comparator.comparingLong(Product::getId).reversed())  // newest first
            .limit(limit)
            .collect(Collectors.toList());
}
```

Key points:
- `Boolean.TRUE.equals(...)` is null-safe — a `null` inStock value is treated as false
- Sorting by ID descending works as a "newest first" order because IDs are assigned sequentially
- `limit(limit)` caps the result — the home page passes `6`

---

## Limitation: data is lost on restart

Because everything lives in RAM, restarting the app loses all data. This is fine for learning. When you're ready for persistence, see `05-adding-database-later.md`.
