package com.example.real_estate_property_listings_portal.review.service;

import com.example.real_estate_property_listings_portal.review.model.Review;
import com.example.real_estate_property_listings_portal.review.model.ReviewForm;
import com.example.real_estate_property_listings_portal.review.repository.ReviewRepository;
import com.example.real_estate_property_listings_portal.user.security.CurrentUser;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final JdbcTemplate jdbcTemplate;
    private final CurrentUser currentUser;

    public ReviewService(
            ReviewRepository reviewRepository,
            JdbcTemplate jdbcTemplate,
            CurrentUser currentUser) {

        this.reviewRepository = reviewRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.currentUser = currentUser;
    }

    public List<Review> getPropertyReviews(Long propertyId) {
        requireProperty(propertyId);

        return reviewRepository.findByPropertyIdAndStatus(
                propertyId, "PUBLISHED"
        );
    }

    public List<Review> getAgentReviews(Long agentId) {
        requireAgent(agentId);

        return reviewRepository.findByAgentIdAndStatus(
                agentId, "PUBLISHED"
        );
    }

    public List<Review> getMyReviews() {
        return reviewRepository.findByUserId(currentUser.id());
    }

    public Review getMyReview(Long reviewId) {
        Long userId = currentUser.id();

        requirePositiveId(reviewId, "Review");

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Review not found."));

        if (!userId.equals(review.getUserId())) {
            throw new AccessDeniedException(
                    "You can only manage your own reviews."
            );
        }

        return review;
    }

    @Transactional
    public Review createReview(ReviewForm form) {
        // Also verifies that the account is still active.
        Long userId = currentUser.id();

        validateContent(form);

        boolean hasProperty = form.getPropertyId() != null;
        boolean hasAgent = form.getAgentId() != null;

        if (hasProperty == hasAgent) {
            throw new IllegalArgumentException(
                    "Select exactly one property or agent."
            );
        }

        if (hasProperty) {
            requireProperty(form.getPropertyId());
        } else {
            requireAgent(form.getAgentId());
        }

        Review review = new Review();
        review.setUserId(userId);
        review.setPropertyId(form.getPropertyId());
        review.setAgentId(form.getAgentId());
        review.setRating(form.getRating());
        review.setComment(form.getComment().trim());
        review.setStatus("PUBLISHED");

        return reviewRepository.saveAndFlush(review);
    }

    @Transactional
    public Review updateReview(Long reviewId, ReviewForm form) {
        Review review = getMyReview(reviewId);

        validateContent(form);

        // The original author, target and status remain unchanged.
        review.setRating(form.getRating());
        review.setComment(form.getComment().trim());

        return reviewRepository.saveAndFlush(review);
    }

    @Transactional
    public void deleteReview(Long reviewId) {
        Review review = getMyReview(reviewId);

        reviewRepository.delete(review);
        reviewRepository.flush();
    }

    private void validateContent(ReviewForm form) {
        if (form == null) {
            throw new IllegalArgumentException(
                    "Review details are required."
            );
        }

        Integer rating = form.getRating();

        if (rating == null || rating < 1 || rating > 5) {
            throw new IllegalArgumentException(
                    "Select a rating between 1 and 5."
            );
        }

        String comment = form.getComment();

        if (comment == null || comment.isBlank()) {
            throw new IllegalArgumentException(
                    "Comment cannot be empty."
            );
        }

        if (comment.length() > 3000) {
            throw new IllegalArgumentException(
                    "Comment must not exceed 3,000 characters."
            );
        }
    }

    private void requireProperty(Long propertyId) {
        requirePositiveId(propertyId, "Property");

        Boolean exists = jdbcTemplate.queryForObject(
                """
                SELECT EXISTS (
                    SELECT 1
                    FROM public.properties
                    WHERE property_id = ?
                )
                """,
                Boolean.class,
                propertyId
        );

        if (!Boolean.TRUE.equals(exists)) {
            throw new IllegalArgumentException(
                    "Property does not exist."
            );
        }
    }

    private void requireAgent(Long agentId) {
        requirePositiveId(agentId, "Agent");

        Boolean exists = jdbcTemplate.queryForObject(
                """
                SELECT EXISTS (
                    SELECT 1
                    FROM public.agents
                    WHERE agent_id = ?
                )
                """,
                Boolean.class,
                agentId
        );

        if (!Boolean.TRUE.equals(exists)) {
            throw new IllegalArgumentException(
                    "Agent does not exist."
            );
        }
    }

    private void requirePositiveId(Long id, String label) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    label + " ID must be a positive number."
            );
        }
    }
}