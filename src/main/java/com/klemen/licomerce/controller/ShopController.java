package com.klemen.licomerce.controller;

import com.klemen.licomerce.model.Product;
import com.klemen.licomerce.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Customer-facing shop pages.
 *
 * @Controller          — marks this as an MVC controller; methods return view names.
 * @RequestMapping      — base path for all methods in this class.
 * Model                — a map passed to the Thymeleaf template; holds the data the template displays.
 * @PathVariable        — binds a URL segment like {id} to a method parameter.
 */
@Controller
@RequestMapping("/shop")
public class ShopController {

    private final ProductService productService;

    // Constructor injection — Spring automatically provides the ProductService bean.
    public ShopController(ProductService productService) {
        this.productService = productService;
    }

    /** GET /shop — lists all products */
    @GetMapping
    public String index(Model model) {
        model.addAttribute("products", productService.findAll());
        return "shop/index"; // → src/main/resources/templates/shop/index.html
    }

    /** GET /shop/{id} — shows details for a single product */
    @GetMapping("/{id}")
    public String product(@PathVariable Long id, Model model) {
        Product product = productService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
        model.addAttribute("product", product);
        return "shop/product"; // → src/main/resources/templates/shop/product.html
    }
}
