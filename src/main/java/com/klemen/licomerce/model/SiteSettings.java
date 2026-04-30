package com.klemen.licomerce.model;

/**
 * Holds site-wide settings: name, description, and logo.
 *
 * Structured as a proper model — ready to become a JPA @Entity later.
 * When we add the database, this class will get:
 *   @Entity
 *   @Id + @GeneratedValue on the id field
 *   @Table(name = "site_settings")
 *
 * There will always be exactly one row in that table (singleton pattern).
 */
public class SiteSettings {

    private Long id;              // will be @Id when JPA is added
    private String siteName;      // shown in navbar and browser tab
    private String bannerTitle;   // big h1 in the hero section on the home page
    private String description;   // paragraph below the banner title
    private String logoFileName;  // filename of uploaded logo image, e.g. "abc_logo.png"

    public SiteSettings() {
        this.siteName    = "LiComerce";
        this.bannerTitle = "Welcome to LiComerce";
        this.description =
                "Your destination for quality products at fair prices. " +
                "Browse our curated selection and find something you'll love.";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSiteName() { return siteName; }
    public void setSiteName(String siteName) { this.siteName = siteName; }

    public String getBannerTitle() { return bannerTitle; }
    public void setBannerTitle(String bannerTitle) { this.bannerTitle = bannerTitle; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLogoFileName() { return logoFileName; }
    public void setLogoFileName(String logoFileName) { this.logoFileName = logoFileName; }
}
