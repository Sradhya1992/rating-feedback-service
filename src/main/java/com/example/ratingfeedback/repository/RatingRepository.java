package com.example.ratingfeedback.repository;

import com.example.ratingfeedback.domain.ParticipantType;
import com.example.ratingfeedback.domain.Rating;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RatingRepository extends JpaRepository<Rating, UUID> {

    List<Rating> findByTripIdOrderByCreatedAtDesc(Long tripId);

    List<Rating> findAllByOrderByCreatedAtDesc();

    List<Rating> findByTargetType(ParticipantType targetType);

    List<Rating> findByTargetTypeAndTargetIdOrderByCreatedAtDesc(ParticipantType targetType, Long targetId);

    boolean existsBySourceRatingId(Long sourceRatingId);

    Optional<Rating> findByTripIdAndRaterTypeAndRaterIdAndTargetTypeAndTargetId(
            Long tripId,
            ParticipantType raterType,
            Long raterId,
            ParticipantType targetType,
            Long targetId
    );
}
