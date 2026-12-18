package com.example.real_estate_property_listings_portal.favorite.repository;

import com.example.real_estate_property_listings_portal.favorite.model.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    // Retrieve all favorite records for a specific user
    List<Favorite> findByUserId(Long userId);

    // Find a specific favorite entry by user ID and property ID
    Optional<Favorite> findByUserIdAndPropertyId(Long userId, Long propertyId);

    // Check if a property is already marked as favorite by the user
    boolean existsByUserIdAndPropertyId(Long userId, Long propertyId);
    Optional<Favorite> findByFavoriteIdAndUserId(Long favoriteId, Long userId);
}