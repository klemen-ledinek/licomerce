# 06 — CSS, Frontend Technologies & When to Use What

## Where is CSS in our app?

We load Bootstrap from a CDN directly in each HTML file:

```html
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
```

That one line gives us all the grid, buttons, cards, etc.
The browser fetches that file from the internet on first load, then caches it.

### Where to put YOUR own CSS

**Option 1 — inline `<style>` block in the HTML file (what we do now):**
```html
<style>
    .product-img { height: 220px; object-fit: cover; }
    .card:hover  { transform: translateY(-4px); }
</style>
```
Fine for small amounts of custom CSS. Gets messy fast.

**Option 2 — static CSS file (the proper way):**

Create the file:
```
src/main/resources/static/css/styles.css
```

Link it in HTML:
```html
<link rel="stylesheet" href="/css/styles.css">
```

Spring Boot automatically serves everything in `src/main/resources/static/`
as a public file — no controller needed. Same works for `/js/`, `/images/`, etc.

```
src/main/resources/static/
├── css/
│   └── styles.css      → served at /css/styles.css
├── js/
│   └── main.js         → served at /js/main.js
└── images/
    └── logo.png        → served at /images/logo.png
```

---

## What is a CDN?

CDN = Content Delivery Network. Instead of hosting Bootstrap yourself,
you link to a file hosted on a fast global server (jsDelivr, unpkg, etc.).

**Pros:** zero setup, browser may already have it cached from another site.
**Cons:** requires internet, you depend on a third party.

For production you'd usually download the CSS and host it yourself (or use a build tool).

---

## Frontend technology landscape

There are three fundamentally different approaches to building web UIs.
Each solves a different problem.

---

### Approach 1 — Server-Side Rendering (what we use)

**How it works:**
The server builds the complete HTML page and sends it. The browser just displays it.

```
Request → Server runs Java → Thymeleaf fills HTML → sends complete page
```

**CSS lives:** in static files or CDN links inside the HTML templates.
**JavaScript:** optional, only for small interactions (dropdown menus, confirmations).

**Pros:**
- Simple mental model — one language (Java), one place for logic
- Fast initial page load (HTML arrives ready to display)
- Great for SEO (search engines see full content immediately)
- No API layer needed — controller talks directly to service

**Cons:**
- Every navigation reloads the full page (feels less "app-like")
- Hard to build highly interactive UIs (drag-and-drop, real-time updates)
- Frontend and backend tightly coupled — same team must do both

**Use when:**
- Content sites, blogs, admin panels, e-commerce catalogues
- Small team or solo developer
- SEO matters
- The UI is mostly "show data, submit forms"
- ✅ Our licomerce app — perfect fit

---

### Approach 2 — Single Page Application (SPA)

**Examples:** React, Vue, Angular

**How it works:**
The server sends one minimal HTML file + a large JavaScript bundle.
JavaScript runs in the browser and builds/updates the UI itself.
Data comes from a separate **REST API** (JSON, not HTML).

```
Request → Server sends empty HTML + JS bundle
        → JS runs in browser
        → JS calls GET /api/products → gets JSON
        → JS builds the HTML in the browser
```

**CSS lives:** in `.css` files imported into JavaScript components, or CSS-in-JS.

**Pros:**
- Feels like a native app — instant navigation, no full page reloads
- Rich interactivity (real-time, drag-and-drop, complex state)
- Frontend and backend are fully separated — different teams, different repos
- Mobile app can reuse the same API

**Cons:**
- Much more complexity — two separate apps (frontend + backend API)
- Slower initial load (browser must download and run JS before showing anything)
- SEO harder (page is empty until JS runs — fixable with SSR frameworks like Next.js)
- More to learn: component model, state management, build tools (webpack/vite)

**Use when:**
- Dashboard with lots of live updates (analytics, chat, notifications)
- App-like experience matters more than SEO
- Large team with dedicated frontend developers
- You need a mobile app that reuses the same backend API

---

### Approach 3 — Hybrid / "Islands"

**Examples:** HTMX, Next.js, Nuxt, Astro

**How it works:**
Server-side rendering as the base, but specific parts of the page update
dynamically without a full reload.

**HTMX** (the simplest hybrid option):
```html
<!-- This button fetches /shop/products and swaps the result into #product-list -->
<button hx-get="/shop/products"
        hx-target="#product-list"
        hx-swap="innerHTML">
    Load More
</button>
```
No JavaScript to write. The server still returns HTML fragments, not JSON.
Works perfectly with Thymeleaf.

**Next.js / Nuxt:**
Full React/Vue apps that also render on the server — you get SEO + SPA feel.
More complex, but best of both worlds.

**Use when:**
- You want mostly SSR but need a few dynamic bits (infinite scroll, live search, tabs)
- HTMX: you like the simplicity of Thymeleaf but want smoother UX
- Next.js: you need both SEO and rich interactivity at scale

---

## Decision guide

```
Do you need SEO?
├── Yes → Is the UI mostly static forms/tables?
│         ├── Yes → Thymeleaf (SSR)  ✅ our app
│         └── No  → Next.js / Nuxt (SSR + React/Vue)
│
└── No  → Is it highly interactive? (real-time, complex state)
          ├── Yes → React / Vue SPA
          └── No  → Thymeleaf + HTMX for dynamic bits
```

---

## What changes if we switch to React/Vue later?

The **Java backend stays mostly the same** — you just expose REST endpoints
instead of returning view names:

```java
// Thymeleaf (now)             // REST API (later)
return "shop/index";           return ResponseEntity.ok(products);
```

The service layer (`ProductService`, `ImageService`) doesn't change at all.
Only controllers change. This is why keeping business logic in services matters.
```
