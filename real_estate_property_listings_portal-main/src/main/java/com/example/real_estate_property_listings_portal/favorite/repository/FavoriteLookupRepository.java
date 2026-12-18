package com.example.real_estate_property_listings_portal.favorite.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class FavoriteLookupRepository {

    private final JdbcTemplate jdbcTemplate;

    public FavoriteLookupRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean userExists(Long userId) {
        return Boolean.TRUE.equals(
                jdbcTemplate.queryForObject(
                        "SELECT EXISTS (SELECT 1 FROM public.users WHERE user_id = ?)",
                        Boolean.class,
                        userId
                )
        );
    }

    public boolean propertyExists(Long propertyId) {
        return Boolean.TRUE.equals(
                jdbcTemplate.queryForObject(
                        "SELECT EXISTS (SELECT 1 FROM public.properties WHERE property_id = ?)",
                        Boolean.class,
                        propertyId
                )
        );
    }
}