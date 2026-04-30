package com.klemen.licomerce.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Handles the contact form submission.
 * For now we just log the message — email sending can be added later (e.g. Spring Mail).
 */
@Controller
public class ContactController {

    private static final Logger log = LoggerFactory.getLogger(ContactController.class);

    @PostMapping("/contact")
    public String submit(@RequestParam String name,
                         @RequestParam String email,
                         @RequestParam String message) {

        log.info("Contact form — from: {} <{}>, message: {}", name, email, message);

        // PRG pattern: redirect so browser refresh doesn't resubmit the form
        return "redirect:/?contacted=true";
    }
}
