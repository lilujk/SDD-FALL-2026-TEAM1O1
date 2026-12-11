package com.team1O1.api.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS configuration that lets the frontend call this API from another origin.
 * Applies to every route.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    /**
     * Allows cross-origin requests to every route from the local dev server and the
     * deployed frontends.
     * Allows GET, POST, PUT, PATCH, DELETE and OPTIONS requests with any header,
     * and with credentials
     * such as cookies.
     *
     * @param registry the registry to add the CORS mapping to
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:3000", "https://1o1.nhu-code.com", "https://sdd-art101.vercel.app") // your
                                                                                                                      // Next.js
                                                                                                                      // origin(s)
                .allowedMethods("GET", "POST", "OPTIONS", "PUT", "PATCH", "DELETE")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}