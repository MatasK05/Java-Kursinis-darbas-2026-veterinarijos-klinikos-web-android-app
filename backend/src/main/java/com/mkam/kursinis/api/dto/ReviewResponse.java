package com.mkam.kursinis.api.dto;

import com.mkam.kursinis.model.Review;
import java.time.LocalDateTime;

public record ReviewResponse(Long id, Long authorId, String authorName, int rating, Integer petBehaviourRating,
                             String comment, boolean aboutProvider, LocalDateTime created) {
    public static ReviewResponse from(Review review) {
        return new ReviewResponse(review.getId(), review.getAuthor().getId(), review.getAuthor().getFullName(),
                review.getRating(), review.getPetBehaviourRating(), review.getComment(), review.isAboutProvider(),
                review.getDateCreated());
    }
}
