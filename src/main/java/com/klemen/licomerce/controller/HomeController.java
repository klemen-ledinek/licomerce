package com.klemen.licomerce.controller;

import com.klemen.licomerce.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final ProductService productService;

    public HomeController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/")
    public String home(Model model,
                       @RequestParam(required = false) String contacted) {
        // siteSettings is injected globally by GlobalModelAdvice — no need to add it here
        model.addAttribute("recentProducts", productService.findRecent(6));
        model.addAttribute("contacted", contacted != null);
        return "home/index";
    }
}
