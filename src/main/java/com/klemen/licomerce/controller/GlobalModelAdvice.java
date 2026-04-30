package com.klemen.licomerce.controller;

import com.klemen.licomerce.model.SiteSettings;
import com.klemen.licomerce.service.SiteSettingsService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Injects siteSettings into the Model for EVERY controller automatically.
 *
 * @ControllerAdvice — intercepts all @Controller classes.
 * @ModelAttribute   — the returned value is added to every template's Model
 *                     under the key "siteSettings" before the controller method runs.
 *
 * This means every Thymeleaf template can use ${siteSettings.siteName},
 * ${siteSettings.logoFileName}, etc. — without each controller adding it manually.
 * Perfect for data that appears on every page, like a navbar brand.
 */
@ControllerAdvice
public class GlobalModelAdvice {

    private final SiteSettingsService siteSettingsService;

    public GlobalModelAdvice(SiteSettingsService siteSettingsService) {
        this.siteSettingsService = siteSettingsService;
    }

    @ModelAttribute("siteSettings")
    public SiteSettings siteSettings() {
        return siteSettingsService.getSettings();
    }
}
