# 05 — Adding a Database Later

The app currently stores products in RAM. This doc describes exactly what changes when you add a real database. The change is smaller than you might expect because the service API (`findAll`, `findById`, `save`, `delete`) stays the same — only the *implementation* changes.

---

## Step 1 — Add dependencies to pom.xml

```xml
<!-- Spring Data JPA — the ORM layer -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<!-- H2 in-memory DB (easy to start, no install required) -->
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>

<!-- OR for PostgreSQL:
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
-->
```

---

## Step 2 — Add JPA annotations to Product

```java
import jakarta.persistence.*;   // Jakarta EE (Spring Boot 3+)

@Entity                          // marks this class as a DB table
@Table(name = "products")        // optional: customise table name
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // auto-increment PK
    private Long id;

    private String name;
    private String description;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    private Integer quantity;
    private String imageFileName;

    // getters/setters stay the same
}
```

### Key JPA annotations

| Annotation | Meaning |
|---|---|
| `@Entity` | This class maps to a DB table |
| `@Id` | This field is the primary key |
| `@GeneratedValue` | DB auto-generates the ID |
| `@Column` | Customise column name/constraints |

---

## Step 3 — Create a Repository interface

Replace the `ConcurrentHashMap` with a Spring Data interface:

```java
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
    // JpaRepository<EntityType, IdType>
    // You get findAll(), findById(), save(), delete() for FREE
    // Spring generates the SQL implementation automatically
}
```

You get these methods with **zero SQL**:
- `findAll()` → `SELECT * FROM products`
- `findById(id)` → `SELECT * FROM products WHERE id = ?`
- `save(product)` → `INSERT` or `UPDATE`
- `deleteById(id)` → `DELETE FROM products WHERE id = ?`

---

## Step 4 — Update ProductService

```java
@Service
public class ProductService {

    // Inject the repository instead of a Map
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> findAll() {
        return productRepository.findAll();      // was: new ArrayList<>(store.values())
    }

    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);   // same signature, same usage
    }

    public Product save(Product product) {
        return productRepository.save(product);  // was: store.put(…)
    }

    public void delete(Long id) {
        productRepository.deleteById(id);        // was: store.remove(id)
    }
}
```

**The controllers and templates do not change at all.**

---

## Step 5 — Configure the database

### H2 (for development)
```properties
spring.datasource.url=jdbc:h2:mem:licomercedb
spring.jpa.hibernate.ddl-auto=create-drop   # creates tables on start, drops on stop
spring.h2.console.enabled=true              # web UI at http://localhost:8080/h2-console
spring.jpa.show-sql=true                    # log SQL to console (useful for learning)
```

### PostgreSQL (for production)
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/licomerce
spring.datasource.username=postgres
spring.datasource.password=yourpassword
spring.jpa.hibernate.ddl-auto=update       # adds/updates columns, never drops
```

---

## Summary of changes

| What | Before (in-memory) | After (JPA) |
|---|---|---|
| Storage | `ConcurrentHashMap` | Database table |
| IDs | `AtomicLong` counter | `@GeneratedValue` |
| Persistence | Lost on restart | Survives restart |
| `ProductService` | ~40 lines | ~20 lines (simpler) |
| `@PostConstruct` data | Needed for samples | Use `data.sql` file |
| Controllers | No change | No change |
| Templates | No change | No change |
