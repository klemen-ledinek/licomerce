# 04 — File Uploads & Serving Images

Handling images involves two things:
1. **Storing** the file when the admin uploads it
2. **Serving** the file so the browser can load it

---

## How uploading works

### 1. HTML form (template side)

```html
<form action="/admin/products" method="post" enctype="multipart/form-data">
    <input type="file" name="image" accept="image/*">
    <button type="submit">Save</button>
</form>
```

`enctype="multipart/form-data"` tells the browser to encode the file as binary in the request body.

### 2. Controller (Java side)

Spring automatically parses the multipart request and gives you a `MultipartFile`:

```java
@PostMapping("/products")
public String create(@RequestParam String name,
                     @RequestParam(required = false) MultipartFile image) throws IOException {

    if (image != null && !image.isEmpty()) {
        String filename = imageService.store(image);
        product.setImageFileName(filename);
    }
    // …
}
```

`required = false` means the user can submit the form without choosing a file.

### 3. ImageService — saving to disk

```java
public String store(MultipartFile file) throws IOException {
    Path uploadPath = Paths.get(uploadDir);           // "uploads" directory
    if (!Files.exists(uploadPath)) {
        Files.createDirectories(uploadPath);          // create if missing
    }

    // UUID prefix prevents collisions if two users upload "photo.jpg"
    String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
    Files.copy(file.getInputStream(), uploadPath.resolve(filename));
    return filename;
}
```

The file ends up at `uploads/abc123-uuid_photo.jpg` on disk.

---

## How serving works

By default Spring Boot only serves static files from `src/main/resources/static/`. The `uploads/` folder is outside the classpath, so we configure a custom resource handler:

```java
// WebConfig.java
@Override
public void addResourceHandlers(ResourceHandlerRegistry registry) {
    registry.addResourceHandler("/uploads/**")
            .addResourceLocations("file:" + uploadDir + "/");
}
```

This maps:
```
HTTP GET /uploads/abc123_photo.jpg
        ↓
reads   uploads/abc123_photo.jpg  from disk
        ↓
sends   file bytes to browser
```

`"file:"` prefix = filesystem path (vs `"classpath:"` for resources in the JAR).

---

## Displaying in templates

```html
<img th:if="${product.imageFileName != null}"
     th:src="@{'/uploads/' + ${product.imageFileName}}"
     alt="Product image">
```

---

## Configuration

```properties
# application.properties
app.upload.dir=uploads                        # relative to where you run the app
spring.servlet.multipart.max-file-size=10MB   # max single file size
spring.servlet.multipart.max-request-size=10MB
```

---

## What happens on delete / image replace

When a product is deleted or its image is replaced, we clean up the old file:

```java
imageService.delete(product.getImageFileName());
// → Files.deleteIfExists(Paths.get(uploadDir).resolve(filename))
```

This prevents orphaned files accumulating on disk.
