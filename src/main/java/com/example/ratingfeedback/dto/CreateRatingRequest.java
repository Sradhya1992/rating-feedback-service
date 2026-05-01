package com.example.ratingfeedback.dto;

import com.example.ratingfeedback.domain.ParticipantType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateRatingRequest(
        @NotNull ParticipantType raterType,
        @NotNull Long raterId,
        @NotNull ParticipantType targetType,
        @NotNull Long targetId,
        @NotNull @Min(1) @Max(5) Integer score,
        @Size(max = 1000) String feedback
) {
}
