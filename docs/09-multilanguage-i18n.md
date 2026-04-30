# 09 — Multilanguage Support (i18n)

i18n = internationalisation (18 letters between i and n).

## How it works in Spring Boot + Thymeleaf

```
Request comes in
    ↓
CookieLocaleResolver reads "lang" cookie → Locale.ENGLISH or Locale.forLanguageTag("sl")
    ↓
LocaleChangeInterceptor checks for ?lang=xx in the URL
    → if found: update cookie, continue
    ↓
Controller runs, returns view name
    ↓
Thymeleaf renders template
    → #{nav.home} → reads messages_sl.properties → "Domov"
    ↓
Translated HTML sent to browser
```

---

## File structure

```
src/main/resources/
├── messages.properties       ← default (English)
└── messages_sl.properties    ← Slovenian
```

Spring Boot loads the file matching the current locale automatically.
If a key is missing in `messages_sl.properties`, Spring falls back to `messages.properties`.

### Key naming convention

Organised by page/section using dot notation:

```properties
nav.home=Home
shop.title=Our Products
contact.send=Send Message
product.in_stock=✔ In stock
```

---

## Three components in WebConfig

### 1. CookieLocaleResolver — stores the locale choice

```java
@Bean
public LocaleResolver localeResolver() {
    CookieLocaleResolver resolver = new CookieLocaleResolver("lang");
    resolver.setDefaultLocale(Locale.ENGLISH);
    return resolver;
}
```

The user's language choice is saved in a browser cookie named `"lang"`.
It persists across page loads and browser restarts.

**Why not SessionLocaleResolver?**
Session is lost when the browser closes — the user would have to switch language again on every visit.

### 2. LocaleChangeInterceptor — switches language via URL param

```java
@Bean
public LocaleChangeInterceptor localeChangeInterceptor() {
    LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
    interceptor.setParamName("lang");
    return interceptor;
}
```

Watches every request. When it sees `?lang=sl`, it updates the cookie and the rest of
the request proceeds in Slovenian. The `?lang=` parameter does NOT need to be on every URL —
only on the switch link.

### 3. addInterceptors — registers the interceptor

```java
@Override
public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(localeChangeInterceptor());
}
```

Without this, Spring MVC would not call the interceptor.

---

## Thymeleaf message expression: `#{key}`

```html
<!-- Reads from messages.properties (or messages_sl.properties etc.) -->
<h1 th:text="#{shop.title}">Our Products</h1>

<!-- In attributes too -->
<input th:placeholder="#{contact.name_placeholder}">

<!-- With parameters (e.g. "5 products found") -->
<p th:text="#{shop.count(${count})}">Products</p>
```

In `messages.properties`:
```properties
shop.count={0} products found
```

In `messages_sl.properties`:
```properties
shop.count=Najdenih {0} izdelkov
```

---

## Language switcher — Bootstrap dropdown

We use a Bootstrap dropdown instead of plain links so only the current language is visible until the user clicks:

```html
<div class="dropdown ms-2">
    <!-- Shows current language (EN / SL) as button label -->
    <button class="btn btn-sm btn-outline-light dropdown-toggle"
            data-bs-toggle="dropdown"
            th:text="${#locale.language.toUpperCase()}">EN</button>

    <ul class="dropdown-menu dropdown-menu-end">
        <!-- Only show English if not already in English -->
        <li th:if="${#locale.language != 'en'}">
            <a class="dropdown-item" href="?lang=en">English</a>
        </li>
        <!-- Only show Slovenian if not already in Slovenian -->
        <li th:if="${#locale.language != 'sl'}">
            <a class="dropdown-item" href="?lang=sl">Slovenščina</a>
        </li>
    </ul>
</div>
```

`${#locale.language}` returns the two-letter code (`en`, `sl`) of the active locale.
Plain `?lang=en` (no path) means "current URL + this param" — it switches language without leaving the page.
`LocaleChangeInterceptor` picks it up, updates the cookie, and the page reloads in the new language.

**Bootstrap JS is required** for the dropdown to open. Make sure every page that uses the navbar includes:

```html
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
```

---

## Navbar fragment — avoiding duplication

Instead of copying the navbar into every template, we define it once:

```
templates/fragments/navbar.html   ← one definition
```

And include it in each page:

```html
<div th:replace="~{fragments/navbar :: navbar('home')}"></div>
<div th:replace="~{fragments/navbar :: navbar('shop')}"></div>
```

`th:replace` — replaces the `<div>` with the fragment content entirely.
The `'home'` / `'shop'` parameter is used inside the fragment to mark the active nav link.

---

## What to translate and what NOT to

| Translate ✅ | Do NOT translate ❌ |
|---|---|
| Nav links, button labels | Product names and descriptions |
| Section headings | Site name, banner title (entered by admin) |
| Form placeholders, error messages | Uploaded image alt text |
| "In stock" / "Out of stock" | |
| Admin panel UI (buttons, headings) | |

The admin panel is fully translated in this project — all button labels, column headers, and form labels use `#{admin.*}` keys.

Product content is entered by the admin — if you want multilingual products,
that requires a different approach (multiple description fields per language,
or a separate translation table in the database).

---

## Adding a third language

1. Create `messages_de.properties` (German, etc.)
2. Add `<a href="?lang=de">DE</a>` to the navbar fragment
3. Done — no Java code changes needed

---

## Spring Boot auto-configuration note

Spring Boot automatically creates a `MessageSource` bean that reads `messages*.properties`
from the classpath. You do NOT need to declare it manually.
The only things you configure manually are `LocaleResolver` and `LocaleChangeInterceptor`.
