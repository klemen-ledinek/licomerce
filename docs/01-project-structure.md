# 01 — Project Structure

## What Spring Boot gives you

When you run `mvn spring-boot:run`, Spring Boot:
1. Scans all classes under `com.klemen.licomerce` for annotations
2. Creates and wires all the beans (services, controllers, etc.)
3. Starts an embedded Tomcat server on port 8080

You write **zero** XML config. Annotations do all the wiring.

---

## Package layout

```
src/main/java/com/klemen/licomerce/
│
├── LicomerceApplication.java      ← entry point, @SpringBootApplication
│
├── model/
│   ├── Product.java               ← plain Java class (no DB annotations yet)
│   └── SiteSettings.java          ← site name, logo, banner title, description
│
├── service/
│   ├── ProductService.java        ← product CRUD + in-memory storage
│   ├── ImageService.java          ← handles file upload/delete on disk
│   └── SiteSettingsService.java   ← holds a single SiteSettings instance
│
├── controller/
│   ├── GlobalModelAdvice.java     ← injects siteSettings into every template
│   ├── HomeController.java        ← landing page (/)
│   ├── ShopController.java        ← customer-facing pages (/shop)
│   ├── AdminController.java       ← admin pages (/admin)
│   └── ContactController.java     ← handles contact form POST (/contact)
│
└── config/
    └── WebConfig.java             ← serves uploaded images + i18n config

src/main/resources/
├── application.properties
├── messages.properties            ← English UI strings
├── messages_sl.properties         ← Slovenian translations
└── templates/
    ├── fragments/
    │   ├── navbar.html            ← reusable shop navbar with language switcher
    │   └── admin-navbar.html      ← reusable admin navbar
    ├── home/
    │   └── index.html             ← landing page: hero, marquee, contact form
    ├── shop/
    │   ├── index.html             ← product grid
    │   └── product.html           ← product detail
    └── admin/
        ├── index.html             ← product table
        ├── product-form.html      ← create / edit product
        └── settings.html          ← edit site name, logo, banner, description
```

---

## The MVC pattern

**Model** → `Product`, `SiteSettings` — holds the data
**View** → Thymeleaf HTML templates — displays the data
**Controller** → `HomeController`, `ShopController`, `AdminController`, `ContactController` — handles HTTP requests, loads data, picks the view

```
Browser  →  GET /shop
             ↓
         ShopController.index()
             ↓  calls
         ProductService.findAll()
             ↓  returns List<Product>
         model.addAttribute("products", …)
             ↓
         Thymeleaf renders shop/index.html
             ↓
         HTML sent to browser
```

## URL map

| Method | URL | Controller | Purpose |
|---|---|---|---|
| GET | `/` | `HomeController` | Landing page |
| POST | `/contact` | `ContactController` | Submit contact form |
| GET | `/shop` | `ShopController` | Product grid |
| GET | `/shop/{id}` | `ShopController` | Product detail |
| GET | `/admin` | `AdminController` | Product list |
| GET | `/admin/products/new` | `AdminController` | New product form |
| POST | `/admin/products` | `AdminController` | Create product |
| GET | `/admin/products/{id}/edit` | `AdminController` | Edit product form |
| POST | `/admin/products/{id}` | `AdminController` | Update product |
| POST | `/admin/products/{id}/delete` | `AdminController` | Delete product |
| GET | `/admin/settings` | `AdminController` | Edit site name/logo/banner |
| POST | `/admin/settings` | `AdminController` | Save site settings |

---

## Key annotations

| Annotation | Where | What it does |
|---|---|---|
| `@SpringBootApplication` | Main class | Enables component scan + auto-config |
| `@Controller` | Controller classes | Marks class as MVC controller; methods return view names |
| `@Service` | Service classes | Marks class as a business-logic bean |
| `@Configuration` | Config classes | Marks class as a source of bean definitions |
| `@GetMapping("/path")` | Controller method | Handles HTTP GET to that path |
| `@PostMapping("/path")` | Controller method | Handles HTTP POST to that path |
| `@PathVariable` | Method param | Binds `/products/{id}` → `Long id` |
| `@RequestParam` | Method param | Binds a form field or query param |
| `@Value("${key}")` | Field | Injects a value from application.properties |
| `@ControllerAdvice` | Class | Intercepts all controllers; methods annotated with `@ModelAttribute` run before every request |
| `@ModelAttribute("name")` | Method | Automatically adds the return value to every template's model |
