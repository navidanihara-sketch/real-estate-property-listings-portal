package com.example.real_estate_property_listings_portal.review.repository;

import com.example.real_estate_property_listings_portal.review.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    // Find published reviews for a property
    List<Review> findByPropertyIdAndStatus(
            Long propertyId, String status);

    // Find published reviews for an agent
    List<Review> findByAgentIdAndStatus(
            Long agentId, String status);

    // Find all reviews created by a user
    List<Review> findByUserId(Long userId);

    // Find a user's reviews for a specific property
    List<Review> findByUserIdAndPropertyId(
            Long userId, Long propertyId);

    // Find a user's reviews for a specific agent
    List<Review> findByUserIdAndAgentId(
            Long userId, Long agentId);
}
