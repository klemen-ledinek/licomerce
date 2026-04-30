# 08 — Home Page Patterns

## What the home page does

The landing page (`/`) has three sections:
1. **Hero** — editable description + two call-to-action buttons
2. **Product marquee** — auto-scrolling banner of recent products
3. **Contact form** — name, email, message

---

## Editable content — SiteSettingsService

The hero description is not hardcoded in the template. It lives in `SiteSettingsService`
and the admin can change it at `/admin/settings`.

```java
@Service
public class SiteSettingsService {
    private String description = "Welcome to LiComerce…";

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
```

The controller passes it to the template:

```java
model.addAttribute("description", siteSettingsService.getDescription());
```

The template displays it:

```html
<p th:text="${description}">Default text shown without server</p>
```

**Pattern:** any piece of content that needs to be editable at runtime
follows this same pattern — store in a service, pass via Model, display with `th:text`.

---

## The PRG pattern (Post-Redirect-Get)

Both the contact form and the admin settings use this pattern.

**The problem without PRG:**
```
User fills form → POST /contact → server returns HTML response
User hits browser refresh → browser asks "resend POST?" → form submits AGAIN
```

**The solution — PRG:**
```
User fills form → POST /contact → server returns "redirect:/?contacted=true"
                                          ↓
                               browser follows redirect
                                          ↓
                               GET /?contacted=true → server returns HTML
User hits refresh → re-runs the GET (safe, no side effects)
```

In Spring Boot:
```java
@PostMapping("/contact")
public String submit(@RequestParam String name, …) {
    // do the work
    return "redirect:/?contacted=true";   // ← triggers a redirect
}
```

The `contacted=true` query parameter is then read in the GET handler:
```java
@GetMapping("/")
public String home(Model model,
                   @RequestParam(required = false) String contacted) {
    model.addAttribute("contacted", contacted != null);
    return "home/index";
}
```

And shown in the template:
```html
<div th:if="${contacted}" class="alert alert-success">
    Thanks for reaching out!
</div>
```

**Rule of thumb:** always redirect after a POST. Never return HTML directly from a POST handler.

---

## The infinite scroll marquee

### The CSS

```css
.marquee-wrapper { overflow: hidden; }   /* hides content outside the box */

.marquee-track {
    display: flex;                        /* cards side by side */
    animation: marquee 25s linear infinite;
}
.marquee-track:hover { animation-play-state: paused; }  /* pause on hover */

@keyframes marquee {
    from { transform: translateX(0); }
    to   { transform: translateX(-50%); } /* move left by exactly half the total width */
}
```

### The seamless loop trick

If you animate the track from `0` to `-100%` the cards jump back to the start visibly.
The trick: **duplicate the content** so when the animation reaches -50% (end of original items),
the duplicate seamlessly continues — the reset happens off-screen.

```
[A][B][C][A][B][C]   ← total width = 2x
 |------>|            ← animate to -50% (end of first set)
          |------>|   ← duplicate takes over, animation resets to 0 invisibly
```

Done with JavaScript after the page loads:
```javascript
const track = document.getElementById('marqueeTrack');
const originalHTML = track.innerHTML;

// Step 1: fill the screen — repeat cards until they cover the full viewport width.
// If you skip this, a gap appears when there are only a few products.
while (track.scrollWidth < window.innerWidth) {
    track.innerHTML += originalHTML;
}

// Step 2: duplicate the filled set for the seamless loop.
// The animation moves by -50%, landing exactly at the start of the duplicate.
track.innerHTML += track.innerHTML;
```

Thymeleaf renders the original set; JavaScript fills and duplicates it client-side.

### findRecent() in ProductService

```java
public List<Product> findRecent(int limit) {
    return store.values().stream()
            .sorted(Comparator.comparingLong(Product::getId).reversed())  // newest first
            .limit(limit)
            .collect(Collectors.toList());
}
```

Higher IDs = added later = more recent. Returns up to `limit` products.

---

## Contact form — no email yet

The contact form currently just **logs** the submission:

```java
@PostMapping("/contact")
public String submit(@RequestParam String name,
                     @RequestParam String email,
                     @RequestParam String message) {
    log.info("Contact — from: {} <{}>, message: {}", name, email, message);
    return "redirect:/?contacted=true";
}
```

You can see submissions in the terminal while the app is running.

**To add real email sending later**, add `spring-boot-starter-mail` and use `JavaMailSender`:
```java
// future addition
mailSender.send(message -> {
    message.setTo("you@example.com");
    message.setSubject("New contact from " + name);
    message.setText(messageBody);
});
```
