package com.example.ratingfeedback.service;

import com.example.ratingfeedback.domain.ParticipantType;
import com.example.ratingfeedback.repository.RatingRepository;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class RatingMetrics {

    private final RatingRepository ratingRepository;

    public RatingMetrics(MeterRegistry meterRegistry, RatingRepository ratingRepository) {
        this.ratingRepository = ratingRepository;
        Gauge.builder("avg_driver_rating", this, RatingMetrics::averageDriverRating)
                .description("Average score for ratings where the target is a driver")
                .register(meterRegistry);
    }

    double averageDriverRating() {
        var ratings = ratingRepository.findByTargetType(ParticipantType.DRIVER);
        return ratings.stream().mapToInt(rating -> rating.getScore()).average().orElse(0.0);
    }
}
