package com.example.ratingfeedback;

import com.example.ratingfeedback.config.RatingSeedProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableConfigurationProperties(RatingSeedProperties.class)
public class RatingFeedbackApplication {

    public static void main(String[] args) {
        SpringApplication.run(RatingFeedbackApplication.class, args);
    }
}
