package com.example.ratingfeedback.web;

import com.example.ratingfeedback.domain.ParticipantType;
import com.example.ratingfeedback.dto.CreateRatingRequest;
import com.example.ratingfeedback.dto.RatingResponse;
import com.example.ratingfeedback.dto.RatingSummaryResponse;
import com.example.ratingfeedback.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping("/v1/trips/{tripId}/rating")
    @ResponseStatus(HttpStatus.CREATED)
    public RatingResponse create(@PathVariable Long tripId, @Valid @RequestBody CreateRatingRequest request) {
        return ratingService.create(tripId, request);
    }

    @GetMapping("/v1/trips/{tripId}/ratings")
    public List<RatingResponse> findByTrip(@PathVariable Long tripId) {
        return ratingService.findByTrip(tripId);
    }

    @GetMapping("/v1/ratings")
    public List<RatingResponse> findAll() {
        return ratingService.findAll();
    }

    @GetMapping("/v1/ratings/{id}")
    public RatingResponse findById(@PathVariable UUID id) {
        return ratingService.findById(id);
    }

    @GetMapping("/v1/ratings/{targetType}/{targetId}/summary")
    public RatingSummaryResponse summarize(@PathVariable ParticipantType targetType, @PathVariable Long targetId) {
        return ratingService.summarize(targetType, targetId);
    }
}
