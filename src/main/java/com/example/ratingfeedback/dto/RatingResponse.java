package com.example.ratingfeedback.dto;

import com.example.ratingfeedback.domain.ParticipantType;

import java.time.Instant;
import java.util.UUID;

public record RatingResponse(
        UUID id,
        Long sourceRatingId,
        Long tripId,
        ParticipantType raterType,
        Long raterId,
        ParticipantType targetType,
        Long targetId,
        Integer score,
        String feedback,
        Instant createdAt
) {
}
