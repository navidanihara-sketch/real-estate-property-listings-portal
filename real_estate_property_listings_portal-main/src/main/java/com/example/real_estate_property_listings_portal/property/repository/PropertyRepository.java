package com.example.real_estate_property_listings_portal.property.repository;

import com.example.real_estate_property_listings_portal.property.model.Property;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PropertyRepository
        extends JpaRepository<Property, Long> {

    List<Property> findAllByOrderByCreatedAtDesc();

    List<Property> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);
}