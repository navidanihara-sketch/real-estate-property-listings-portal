package com.example.real_estate_property_listings_portal.favorite.service;

import com.example.real_estate_property_listings_portal.favorite.model.Favorite;
import com.example.real_estate_property_listings_portal.favorite.model.FavoriteCategory;
import com.example.real_estate_property_listings_portal.favorite.repository.FavoriteLookupRepository;
import com.example.real_estate_property_listings_portal.favorite.repository.FavoriteRepository;
import com.example.real_estate_property_listings_portal.user.security.CurrentUser;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final FavoriteLookupRepository lookupRepository;
    private final CurrentUser currentUser;

    public FavoriteService(
            FavoriteRepository favoriteRepository,
            FavoriteLookupRepository lookupRepository,
            CurrentUser currentUser
    ) {
        this.favoriteRepository = favoriteRepository;
        this.lookupRepository = lookupRepository;
        this.currentUser = currentUser;
    }

    public List<Favorite> getMyFavorites() {
        return favoriteRepository.findByUserId(currentUser.id());
    }

    public Favorite getFavoriteById(Long favoriteId) {
        Long userId = currentUser.id();
        validateId(favoriteId, "Favorite ID");

        return favoriteRepository
                .findByFavoriteIdAndUserId(favoriteId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Favorite not found in your favorites."
                ));
    }

    @Transactional
    public Favorite addFavorite(
            Long propertyId,
            FavoriteCategory category,
            String note
    ) {
        Long userId = currentUser.id();

        validateId(propertyId, "Property ID");
        validateCategory(category);

        if (!lookupRepository.propertyExists(propertyId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Property not found."
            );
        }

        if (favoriteRepository.existsByUserIdAndPropertyId(
                userId, propertyId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Property is already in your favorites."
            );
        }

        Favorite favorite = new Favorite(
                userId,
                propertyId,
                category,
                normalizeNote(note)
        );

        return favoriteRepository.saveAndFlush(favorite);
    }

    @Transactional
    public Favorite updateFavorite(
            Long favoriteId,
            FavoriteCategory category,
            String note
    ) {
        Favorite favorite = getFavoriteById(favoriteId);
        validateCategory(category);

        favorite.setCategory(category);
        favorite.setNote(normalizeNote(note));

        return favoriteRepository.saveAndFlush(favorite);
    }

    @Transactional
    public void removeFavorite(Long favoriteId) {
        Favorite favorite = getFavoriteById(favoriteId);

        favoriteRepository.delete(favorite);
        favoriteRepository.flush();
    }

    private String normalizeNote(String note) {
        if (note == null || note.isBlank()) {
            return null;
        }

        String trimmed = note.trim();

        if (trimmed.length() > 2000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Note must be at most 2,000 characters."
            );
        }

        return trimmed;
    }

    private void validateId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " must be a positive number."
            );
        }
    }

    private void validateCategory(FavoriteCategory category) {
        if (category == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please select a favorite category."
            );
        }
    }
}