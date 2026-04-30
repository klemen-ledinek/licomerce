package com.klemen.licomerce.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import java.util.Locale;

/**
 * Configures Spring MVC extras:
 *   1. Serving uploaded images from the external uploads directory.
 *   2. Locale (language) resolution and switching.
 *
 * WebMvcConfigurer — lets you customize Spring MVC without replacing auto-configuration.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.upload.dir}")
    private String uploadDir;

    // ── Image serving ─────────────────────────────────────────────────────────

    /**
     * Maps HTTP /uploads/** to files on disk.
     * "file:" prefix = filesystem path (not classpath).
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadDir + "/");
    }

    // ── Internationalisation (i18n) ───────────────────────────────────────────

    /**
     * CookieLocaleResolver stores the chosen language in a browser cookie.
     *
     * Why a cookie over the alternatives:
     *   SessionLocaleResolver  — locale lost when the browser is closed.
     *   AcceptHeaderResolver   — reads the browser's language setting, user can't switch manually.
     *   CookieLocaleResolver   — persists across sessions, user can switch any time. ✅
     *
     * The cookie is named "lang" and defaults to English.
     */
    @Bean
    public LocaleResolver localeResolver() {
        CookieLocaleResolver resolver = new CookieLocaleResolver("lang");
        resolver.setDefaultLocale(Locale.ENGLISH);
        return resolver;
    }

    /**
     * LocaleChangeInterceptor watches every request for a ?lang=xx query parameter.
     * When found, it updates the cookie and the request continues in the new locale.
     *
     * Example: GET /shop?lang=sl  → switches to Slovenian and shows the shop page.
     * Subsequent requests use Slovenian until ?lang=en switches back.
     */
    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        return interceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor());
    }
}
