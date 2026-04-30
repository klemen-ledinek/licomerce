# LiComerce

A lightweight e-commerce demo built with **Spring Boot**, **Thymeleaf**, and **Bootstrap 5**.
Built as a learning project — see the `docs/` folder for step-by-step explanations of every concept used.

---

## What it does

- **Shop** — product grid, product detail page
- **Admin** — add/edit/delete products, upload images, toggle in-stock status
- **Site settings** — change site name, logo, banner title and description from the admin panel
- **Home page** — hero section, auto-scrolling marquee of recent in-stock products, contact form
- **Multilanguage** — English and Slovenian, persisted in a browser cookie; switchable from the navbar

No database required to run — everything is stored in memory (data resets on restart).

---

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4 |
| Templates | Thymeleaf (server-side rendering) |
| Styling | Bootstrap 5.3.3 (CDN) |
| Build | Maven |

---

## Running locally

**Requirements:** Java 25+, Maven 3.9+

```bash
# Clone the repo
git clone <your-repo-url>
cd licomerce

# Run
mvn spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080).

Admin panel is at [http://localhost:8080/admin](http://localhost:8080/admin).

---

## Project structure

```
src/main/java/com/klemen/licomerce/
├── model/          Product.java, SiteSettings.java
├── service/        ProductService, SiteSettingsService, ImageService
├── controller/     HomeController, ShopController, AdminController,
│                   ContactController, GlobalModelAdvice
└── config/         WebConfig (static file serving + i18n)

src/main/resources/
├── messages.properties         English UI strings
├── messages_sl.properties      Slovenian translations
└── templates/
    ├── fragments/              navbar.html, admin-navbar.html (reusable)
    ├── home/                   Landing page
    ├── shop/                   Product grid + detail
    └── admin/                  Admin product list, form, settings
```

Uploaded images are saved to `uploads/` at the project root (excluded from git).

---

## Learning docs

All concepts are documented step by step in `docs/`:

| File | Topic |
|---|---|
| `01-project-structure.md` | Package layout, MVC pattern, key annotations |
| `02-in-memory-storage.md` | ConcurrentHashMap, AtomicLong, Optional |
| `03-thymeleaf-templates.md` | th:* attributes, fragments, message expressions |
| `04-forms-and-post.md` | Form binding, PRG pattern, multipart uploads |
| `05-adding-database-later.md` | JPA/PostgreSQL migration plan |
| `06-docker.md` | Dockerizing Spring Boot + Postgres |
| `07-image-uploads.md` | MultipartFile, ImageService, static resource serving |
| `08-site-settings.md` | SiteSettings model, GlobalModelAdvice |
| `09-multilanguage-i18n.md` | CookieLocaleResolver, messages.properties, navbar switcher |

---

## Next steps

- [ ] Add PostgreSQL with Spring Data JPA
- [ ] Add user authentication (Spring Security)
- [ ] Shopping cart and order management
