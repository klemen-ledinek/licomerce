# 03 — How Spring Boot Renders HTML (Thymeleaf)

## The big picture

When a browser requests a page like `/shop`, Spring Boot does this:

```
Browser                    Spring Boot (Server)
  |                               |
  |--- GET /shop ---------------->|
  |                               |  1. ShopController.index() runs
  |                               |  2. Calls productService.findAll()
  |                               |  3. Puts products into Model
  |                               |  4. Thymeleaf fills in shop/index.html
  |                               |  5. Returns complete HTML
  |<-- 200 OK (full HTML page) ---|
  |
  | (browser just displays it, no JS framework needed)
```

This is called **Server-Side Rendering (SSR)** — the server builds the full HTML page and sends it. The browser receives plain, complete HTML.

---

## Step 1 — The Controller puts data into the Model

```java
@GetMapping
public String index(Model model) {
    //                ↑
    //     Spring injects this automatically

    model.addAttribute("products", productService.findAll());
    //                  ↑                ↑
    //             key name         the actual data (List<Product>)

    return "shop/index";
    //      ↑
    //  name of the template to render
    //  → src/main/resources/templates/shop/index.html
}
```

`Model` is just a **Map** (`key → value`) that gets passed to the template. Whatever you put in it is available in the HTML.

---

## Step 2 — Thymeleaf fills in the template

Thymeleaf reads the HTML file and replaces all `th:*` attributes with real values before sending it to the browser.

### `th:text` — insert a value as text

```html
<h1 th:text="${product.name}">Placeholder</h1>
```

The `${product.name}` expression reads `product` from the Model, then calls `.getName()`.

**Before Thymeleaf:**
```html
<h1 th:text="${product.name}">Placeholder</h1>
```

**After Thymeleaf (what the browser receives):**
```html
<h1>Wireless Headphones</h1>
```

The `th:text` attribute is removed and the placeholder text is replaced.

---

### `th:each` — loop over a list

```html
<div th:each="product : ${products}">
    <p th:text="${product.name}">Name</p>
    <p th:text="${product.price}">Price</p>
</div>
```

This is like a Java for-each loop. Thymeleaf repeats the `<div>` once for every product in the list.

**If you have 3 products, the browser receives:**
```html
<div>
    <p>Wireless Headphones</p>
    <p>89.99</p>
</div>
<div>
    <p>Classic T-Shirt</p>
    <p>19.99</p>
</div>
<div>
    <p>Spring Boot in Practice</p>
    <p>44.99</p>
</div>
```

---

### `th:if` and `th:unless` — conditionals

```html
<!-- Only renders if the product HAS an image -->
<img th:if="${product.imageFileName != null}"
     th:src="@{'/uploads/' + ${product.imageFileName}}">

<!-- Only renders if the product has NO image -->
<span th:unless="${product.imageFileName != null}">No image</span>
```

`th:unless` is the opposite of `th:if` — renders when the condition is **false**.

If the condition is false, the element is **completely removed** from the output HTML — the browser never sees it.

---

### `th:href` and `th:src` — dynamic URLs

```html
<!-- Build a link to /shop/42 -->
<a th:href="@{/shop/{id}(id=${product.id})}">View</a>

<!-- Load an uploaded image -->
<img th:src="@{'/uploads/' + ${product.imageFileName}}">
```

`@{…}` is Thymeleaf's URL builder. It handles URL encoding automatically (e.g. spaces become `%20`).

---

### `th:action` — form submission URL

```html
<form th:action="@{/admin/products}" method="post">
```

For the edit form, we dynamically switch the URL depending on whether we're creating or editing:

```html
<form th:action="${product.id == null ? '/admin/products' : '/admin/products/' + product.id}"
      method="post">
```

This is a **ternary expression** — same as Java's `condition ? a : b`.

---

## Step 3 — The `${}` expression language

Inside any `th:*` attribute you can use expressions:

| Expression | Meaning | Example |
|---|---|---|
| `${variable}` | Value from Model | `${product.name}` |
| `${object.field}` | Call getter on object | `${product.price}` → calls `getPrice()` |
| `${a == b}` | Comparison | `${product.quantity > 0}` |
| `${a ? b : c}` | Ternary | `${qty > 0 ? 'In stock' : 'Out of stock'}` |
| `@{/path}` | URL builder | `@{/shop/{id}(id=${product.id})}` |
| `#strings.method()` | String utilities | `${#strings.abbreviate(text, 90)}` |
| `#lists.isEmpty()` | List utilities | `${#lists.isEmpty(products)}` |

---

## Why the placeholder text matters

```html
<h1 th:text="${product.name}">Placeholder</h1>
```

The `"Placeholder"` text is only visible if you open the `.html` file directly in your browser (without the server). This is useful for designers — the page looks reasonable even without data. When the server renders it, Thymeleaf replaces it with the real value.

---

## Where templates live

```
src/main/resources/templates/
├── fragments/
│   ├── navbar.html           ← shared shop navbar
│   └── admin-navbar.html     ← shared admin navbar
├── home/
│   └── index.html      ← return "home/index"
├── shop/
│   ├── index.html      ← return "shop/index"
│   └── product.html    ← return "shop/product"
└── admin/
    ├── index.html      ← return "admin/index"
    ├── product-form.html ← return "admin/product-form"
    └── settings.html   ← return "admin/settings"
```

The string you return from a controller maps directly to a file under `templates/`, with `.html` added automatically by Thymeleaf.

---

## Reusable fragments — `th:fragment` and `th:replace`

Copying the navbar into every template is error-prone. Instead, define it once in a fragment file and include it everywhere.

**Define in `fragments/navbar.html`:**

```html
<nav th:fragment="navbar(activePage)" class="navbar navbar-dark bg-dark">
    <!-- nav content here -->
    <a th:classappend="${activePage == 'shop'} ? 'active'" href="/shop">Shop</a>
</nav>
```

**Include in any page:**

```html
<div th:replace="~{fragments/navbar :: navbar('shop')}"></div>
```

`th:replace` — removes the `<div>` entirely and puts the fragment in its place.
The `'shop'` argument lets the fragment know which nav item to highlight.

---

## Message expressions — `#{key}` for multilanguage

Instead of hardcoding English text in templates, use message keys:

```html
<!-- Reads from messages.properties (English) or messages_sl.properties (Slovenian) -->
<button th:text="#{admin.save_product}">Save Product</button>
<span th:text="#{shop.in_stock}">In stock</span>
```

Spring picks the right file based on the user's locale cookie. All UI strings that users see should use `#{}`.

---

## Locale utility — `${#locale.language}`

You can read the current language in templates:

```html
<!-- Shows "EN" or "SL" as the dropdown button label -->
<button th:text="${#locale.language.toUpperCase()}">EN</button>

<!-- Only show "English" option when NOT already in English -->
<li th:if="${#locale.language != 'en'}">
    <a href="?lang=en">English</a>
</li>
```

This powers the language switcher dropdown in the navbar.

---

## Full flow example — visiting /shop/1

```
1. Browser sends:   GET /shop/1

2. Spring routes to:
   ShopController.product(@PathVariable Long id, Model model)
   → id = 1

3. Controller runs:
   Product product = productService.findById(1L);
   model.addAttribute("product", product);
   return "shop/product";

4. Thymeleaf opens:
   templates/shop/product.html

5. Thymeleaf processes each th: attribute:
   th:text="${product.name}"       → "Wireless Headphones"
   th:text="${product.price}"      → "89.99"
   th:if="${product.inStock}"      → true → keeps the element
   th:src="@{'/uploads/' + ...}"   → "/uploads/abc_photo.jpg"
   th:replace="~{fragments/...}"   → inserts navbar HTML

6. Browser receives complete HTML — no JavaScript needed.
```
