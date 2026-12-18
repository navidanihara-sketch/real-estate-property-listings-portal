package com.example.real_estate_property_listings_portal.favorite.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "favorites")
public class Favorite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "favorite_id")
    private Long favoriteId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "property_id", nullable = false)
    private Long propertyId;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 20)
    private FavoriteCategory category = FavoriteCategory.INTERESTED;

    @Column(name = "note")
    private String note;

    @Column(name = "saved_at")
    private OffsetDateTime savedAt;

    public Favorite() {
        this.savedAt = OffsetDateTime.now();
    }

    public Favorite(Long userId, Long propertyId, FavoriteCategory category, String note) {
        this.userId = userId;
        this.propertyId = propertyId;
        this.category = category;
        this.note = note;
        this.savedAt = OffsetDateTime.now();
    }

    // Getters and Setters
    public Long getFavoriteId() { return favoriteId; }
    public void setFavoriteId(Long favoriteId) { this.favoriteId = favoriteId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getPropertyId() { return propertyId; }
    public void setPropertyId(Long propertyId) { this.propertyId = propertyId; }

    public FavoriteCategory getCategory() { return category; }
    public void setCategory(FavoriteCategory category) { this.category = category; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public OffsetDateTime getSavedAt() { return savedAt; }
    public void setSavedAt(OffsetDateTime savedAt) { this.savedAt = savedAt; }
}
