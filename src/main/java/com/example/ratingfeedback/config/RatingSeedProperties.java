package com.example.ratingfeedback.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ratings.seed")
public record RatingSeedProperties(
        boolean enabled,
        String csvPath
) {
}
