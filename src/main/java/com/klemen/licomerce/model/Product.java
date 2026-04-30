package com.klemen.licomerce.model;

import java.math.BigDecimal;

/**
 * Product is a plain Java class (POJO) — no database annotations yet.
 *
 * We write getters and setters explicitly here instead of using Lombok,
 * so you can clearly see what's in the class and how it works.
 * Later you can add Lombok @Data to generate all of this automatically.
 */
public class Product {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Boolean inStock;

    /** Filename of the uploaded image stored on disk, e.g. "abc123_photo.jpg". */
    private String imageFileName;

    public Product() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Boolean isInStock() { return inStock; }
    public void setInStock(Boolean inStock) { this.inStock = inStock; }

    public String getImageFileName() { return imageFileName; }
    public void setImageFileName(String imageFileName) { this.imageFileName = imageFileName; }
}
