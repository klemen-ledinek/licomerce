package com.klemen.licomerce.service;

import com.klemen.licomerce.model.SiteSettings;
import org.springframework.stereotype.Service;

/**
 * Holds the single SiteSettings instance in memory.
 * When we add JPA, this will delegate to a SiteSettingsRepository
 * and load/save the one row in the site_settings table.
 */
@Service
public class SiteSettingsService {

    private final SiteSettings settings = new SiteSettings();

    public SiteSettings getSettings() {
        return settings;
    }
}
