package com.example.ratingfeedback.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "ratings",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_rating_once_per_rater_trip_target",
                columnNames = {"trip_id", "rater_type", "rater_id", "target_type", "target_id"}
        )
)
public class Rating {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "source_rating_id", unique = true)
    private Long sourceRatingId;

    @Column(name = "trip_id", nullable = false)
    private Long tripId;

    @Enumerated(EnumType.STRING)
    @Column(name = "rater_type", nullable = false, length = 20)
    private ParticipantType raterType;

    @Column(name = "rater_id", nullable = false)
    private Long raterId;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false, length = 20)
    private ParticipantType targetType;

    @Column(name = "target_id", nullable = false)
    private Long targetId;

    @Column(nullable = false)
    private Integer score;

    @Column(length = 1000)
    private String feedback;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Rating() {
    }

    public Rating(Long tripId, ParticipantType raterType, Long raterId, ParticipantType targetType,
                  Long targetId, Integer score, String feedback) {
        this(null, tripId, raterType, raterId, targetType, targetId, score, feedback, Instant.now());
    }

    public Rating(Long sourceRatingId, Long tripId, ParticipantType raterType, Long raterId, ParticipantType targetType,
                  Long targetId, Integer score, String feedback, Instant createdAt) {
        this.sourceRatingId = sourceRatingId;
        this.tripId = tripId;
        this.raterType = raterType;
        this.raterId = raterId;
        this.targetType = targetType;
        this.targetId = targetId;
        this.score = score;
        this.feedback = feedback;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public Long getSourceRatingId() {
        return sourceRatingId;
    }

    public Long getTripId() {
        return tripId;
    }

    public ParticipantType getRaterType() {
        return raterType;
    }

    public Long getRaterId() {
        return raterId;
    }

    public ParticipantType getTargetType() {
        return targetType;
    }

    public Long getTargetId() {
        return targetId;
    }

    public Integer getScore() {
        return score;
    }

    public String getFeedback() {
        return feedback;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
