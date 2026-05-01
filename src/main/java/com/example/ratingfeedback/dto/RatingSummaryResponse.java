package com.example.ratingfeedback.dto;

import com.example.ratingfeedback.domain.ParticipantType;

public record RatingSummaryResponse(
        ParticipantType targetType,
        Long targetId,
        long ratingCount,
        double averageScore
) {
}
