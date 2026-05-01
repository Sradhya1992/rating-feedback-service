package com.example.ratingfeedback.service;

import com.example.ratingfeedback.client.TripClient;
import com.example.ratingfeedback.domain.ParticipantType;
import com.example.ratingfeedback.domain.Rating;
import com.example.ratingfeedback.dto.CreateRatingRequest;
import com.example.ratingfeedback.dto.RatingResponse;
import com.example.ratingfeedback.dto.RatingSummaryResponse;
import com.example.ratingfeedback.dto.TripLookupResponse;
import com.example.ratingfeedback.exception.DuplicateRatingException;
import com.example.ratingfeedback.exception.InvalidRatingException;
import com.example.ratingfeedback.exception.ResourceNotFoundException;
import com.example.ratingfeedback.repository.RatingRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class RatingService {

    private final RatingRepository ratingRepository;
    private final TripClient tripClient;
    private final Counter ratingsSubmittedCounter;

    public RatingService(RatingRepository ratingRepository, TripClient tripClient, MeterRegistry meterRegistry) {
        this.ratingRepository = ratingRepository;
        this.tripClient = tripClient;
        this.ratingsSubmittedCounter = Counter.builder("ratings_submitted_total")
                .description("Total number of accepted trip ratings")
                .register(meterRegistry);
    }

    @Transactional
    public RatingResponse create(Long tripId, CreateRatingRequest request) {
        validateParticipants(request);
        TripLookupResponse trip = tripClient.fetchCompletedTrip(tripId);
        validateParticipantsMatchTrip(request, trip);

        ratingRepository.findByTripIdAndRaterTypeAndRaterIdAndTargetTypeAndTargetId(
                tripId,
                request.raterType(),
                request.raterId(),
                request.targetType(),
                request.targetId()
        ).ifPresent(existing -> {
            throw new DuplicateRatingException("This participant has already rated this target for trip %d"
                    .formatted(tripId));
        });

        Rating rating = new Rating(
                tripId,
                request.raterType(),
                request.raterId(),
                request.targetType(),
                request.targetId(),
                request.score(),
                request.feedback()
        );
        Rating saved = ratingRepository.save(rating);
        ratingsSubmittedCounter.increment();
        return RatingMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<RatingResponse> findAll() {
        return ratingRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(RatingMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RatingResponse findById(UUID id) {
        return ratingRepository.findById(id)
                .map(RatingMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Rating %s was not found".formatted(id)));
    }

    @Transactional(readOnly = true)
    public List<RatingResponse> findByTrip(Long tripId) {
        return ratingRepository.findByTripIdOrderByCreatedAtDesc(tripId)
                .stream()
                .map(RatingMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RatingSummaryResponse summarize(ParticipantType targetType, Long targetId) {
        List<Rating> ratings = ratingRepository.findByTargetTypeAndTargetIdOrderByCreatedAtDesc(targetType, targetId);
        double average = ratings.stream()
                .mapToInt(Rating::getScore)
                .average()
                .orElse(0.0);
        return new RatingSummaryResponse(targetType, targetId, ratings.size(), average);
    }

    private void validateParticipants(CreateRatingRequest request) {
        if (request.raterType() == request.targetType()) {
            throw new InvalidRatingException("Ratings must be between a rider and a driver");
        }
        if (request.raterId().equals(request.targetId())) {
            throw new InvalidRatingException("A participant cannot rate themselves");
        }
    }

    private void validateParticipantsMatchTrip(CreateRatingRequest request, TripLookupResponse trip) {
        if (trip.riderId() == null || trip.driverId() == null) {
            return;
        }

        boolean riderMatches = matches(request, ParticipantType.RIDER, trip.riderId());
        boolean driverMatches = matches(request, ParticipantType.DRIVER, trip.driverId());
        if (!riderMatches || !driverMatches) {
            throw new InvalidRatingException("Rating participants do not match the completed trip");
        }
    }

    private boolean matches(CreateRatingRequest request, ParticipantType type, Long participantId) {
        return (request.raterType() == type && request.raterId().equals(participantId))
                || (request.targetType() == type && request.targetId().equals(participantId));
    }
}
