package com.klemen.licomerce.controller;

import com.klemen.licomerce.model.Product;
import com.klemen.licomerce.service.ImageService;
import com.klemen.licomerce.service.ProductService;
import com.klemen.licomerce.service.SiteSettingsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * Admin pages — manage products and site settings.
 *
 * All routes are under /admin.
 * @RequestParam — binds individual form fields from a POST request body.
 * MultipartFile — the uploaded image file from the HTML form (enctype="multipart/form-data").
 * redirect:     — after a POST we redirect to avoid the browser re-submitting on refresh (PRG pattern).
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ProductService productService;
    private final ImageService imageService;
    private final SiteSettingsService siteSettingsService;

    public AdminController(ProductService productService,
                           ImageService imageService,
                           SiteSettingsService siteSettingsService) {
        this.productService = productService;
        this.imageService = imageService;
        this.siteSettingsService = siteSettingsService;
    }

    // -------------------------------------------------------------------------
    // Dashboard
    // -------------------------------------------------------------------------

    /** GET /admin — shows all products in a table */
    @GetMapping
    public String index(Model model) {
        model.addAttribute("products", productService.findAll());
        return "admin/index";
    }

    // -------------------------------------------------------------------------
    // Products — Create
    // -------------------------------------------------------------------------

    /** GET /admin/products/new — shows the blank create form */
    @GetMapping("/products/new")
    public String newForm(Model model) {
        model.addAttribute("product", new Product());
        return "admin/product-form";
    }

    /** POST /admin/products — saves a new product */
    @PostMapping("/products")
    public String create(@RequestParam String name,
                         @RequestParam String description,
                         @RequestParam BigDecimal price,
                         @RequestParam(defaultValue = "false") Boolean inStock,
                         @RequestParam(required = false) MultipartFile image) throws IOException {

        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setInStock(inStock);

        if (image != null && !image.isEmpty()) {
            product.setImageFileName(imageService.store(image));
        }

        productService.save(product);
        return "redirect:/admin";
    }

    // -------------------------------------------------------------------------
    // Products — Edit / Update
    // -------------------------------------------------------------------------

    /** GET /admin/products/{id}/edit — shows the pre-filled edit form */
    @GetMapping("/products/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Product product = productService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
        model.addAttribute("product", product);
        return "admin/product-form";
    }

    /** POST /admin/products/{id} — applies edits to an existing product */
    @PostMapping("/products/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam String name,
                         @RequestParam String description,
                         @RequestParam BigDecimal price,
                         @RequestParam(defaultValue = "false") Boolean inStock,
                         @RequestParam(required = false) MultipartFile image) throws IOException {

        Product product = productService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));

        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setInStock(inStock);

        if (image != null && !image.isEmpty()) {
            if (product.getImageFileName() != null) {
                imageService.delete(product.getImageFileName());
            }
            product.setImageFileName(imageService.store(image));
        }

        productService.save(product);
        return "redirect:/admin";
    }

    // -------------------------------------------------------------------------
    // Products — Delete
    // -------------------------------------------------------------------------

    /** POST /admin/products/{id}/delete — removes a product and its image */
    @PostMapping("/products/{id}/delete")
    public String delete(@PathVariable Long id) throws IOException {
        Product product = productService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));

        if (product.getImageFileName() != null) {
            imageService.delete(product.getImageFileName());
        }

        productService.delete(id);
        return "redirect:/admin";
    }

    // -------------------------------------------------------------------------
    // Site Settings
    // -------------------------------------------------------------------------

    /** GET /admin/settings — edit site name, description and logo */
    @GetMapping("/settings")
    public String settings(@RequestParam(required = false) String saved, Model model) {
        // siteSettings itself is injected globally by GlobalModelAdvice
        model.addAttribute("saved", saved != null);
        return "admin/settings";
    }

    /** POST /admin/settings — save updated site settings */
    @PostMapping("/settings")
    public String saveSettings(@RequestParam String siteName,
                               @RequestParam String bannerTitle,
                               @RequestParam String description,
                               @RequestParam(required = false) MultipartFile logo) throws IOException {
        var settings = siteSettingsService.getSettings();
        settings.setSiteName(siteName);
        settings.setBannerTitle(bannerTitle);
        settings.setDescription(description);

        if (logo != null && !logo.isEmpty()) {
            if (settings.getLogoFileName() != null) {
                imageService.delete(settings.getLogoFileName());
            }
            settings.setLogoFileName(imageService.store(logo));
        }

        return "redirect:/admin/settings?saved=true";
    }
}
