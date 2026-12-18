package com.example.real_estate_property_listings_portal.favorite.controller;

import com.example.real_estate_property_listings_portal.favorite.model.Favorite;
import com.example.real_estate_property_listings_portal.favorite.model.FavoriteCategory;
import com.example.real_estate_property_listings_portal.favorite.service.FavoriteService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public List<Favorite> getMyFavorites() {
        return favoriteService.getMyFavorites();
    }

    @GetMapping("/{id}")
    public Favorite getFavorite(
            @PathVariable("id") Long id
    ) {
        return favoriteService.getFavoriteById(id);
    }

    @PostMapping("/add")
    public ResponseEntity<Favorite> addFavorite(
            @RequestParam("propertyId") Long propertyId,
            @RequestParam(
                    name = "category",
                    defaultValue = "INTERESTED"
            ) FavoriteCategory category,
            @RequestParam(name = "note", required = false) String note
    ) {
        Favorite favorite = favoriteService.addFavorite(
                propertyId,
                category,
                note
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(favorite);
    }

    @PutMapping("/update/{id}")
    public Favorite updateFavorite(
            @PathVariable("id") Long id,
            @RequestParam("category") FavoriteCategory category,
            @RequestParam(name = "note", required = false) String note
    ) {
        return favoriteService.updateFavorite(id, category, note);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> removeFavorite(
            @PathVariable("id") Long id
    ) {
        favoriteService.removeFavorite(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleRequestError(
            ResponseStatusException exception
    ) {
        String message = exception.getReason() == null
                ? "The request could not be completed."
                : exception.getReason();

        return ResponseEntity.status(exception.getStatusCode())
                .body(Map.of("message", message));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> handleAccessDenied(
            AccessDeniedException exception
    ) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of(
                        "message",
                        "Access denied. Sign in with an active account."
                ));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDatabaseConflict(
            DataIntegrityViolationException exception
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of(
                        "message",
                        "This favorite conflicts with existing records. "
                                + "The property may already be in your favorites "
                                + "or related data may have changed."
                ));
    }
}