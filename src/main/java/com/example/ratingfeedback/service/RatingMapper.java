package com.example.ratingfeedback.service;

import com.example.ratingfeedback.domain.Rating;
import com.example.ratingfeedback.dto.RatingResponse;

public final class RatingMapper {

    private RatingMapper() {
    }

    public static RatingResponse toResponse(Rating rating) {
        return new RatingResponse(
                rating.getId(),
                rating.getSourceRatingId(),
                rating.getTripId(),
                rating.getRaterType(),
                rating.getRaterId(),
                rating.getTargetType(),
                rating.getTargetId(),
                rating.getScore(),
                rating.getFeedback(),
                rating.getCreatedAt()
        );
    }
}
