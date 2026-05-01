package com.example.ratingfeedback.dto;

import com.example.ratingfeedback.domain.TripStatus;

public record TripLookupResponse(
        Long id,
        TripStatus status,
        Long riderId,
        Long driverId
) {
}
