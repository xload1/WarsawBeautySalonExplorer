package com.example.wbse.google;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "google.places")
public record GooglePlacesProperties(
        boolean enabled,
        String apiKey,
        int targetCount,
        int pageSize
) {
}
