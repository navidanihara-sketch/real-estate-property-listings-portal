package com.example.real_estate_property_listings_portal.property.service;

import com.example.real_estate_property_listings_portal.agent.model.Agent;
import com.example.real_estate_property_listings_portal.agent.repository.AgentRepository;
import com.example.real_estate_property_listings_portal.property.model.Property;
import com.example.real_estate_property_listings_portal.property.model.PropertyForm;
import com.example.real_estate_property_listings_portal.property.repository.PropertyRepository;
import com.example.real_estate_property_listings_portal.user.security.CurrentUser;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class PropertyService {

    private static final BigDecimal MAX_PRICE =
            new BigDecimal("9999999999999.99");

    private static final BigDecimal MAX_AREA =
            new BigDecimal("999999999999.99");

    private final PropertyRepository propertyRepository;
    private final JdbcTemplate jdbcTemplate;
    private final AgentRepository agentRepository;
    private final CurrentUser currentUser;

    public PropertyService(
            PropertyRepository propertyRepository,
            JdbcTemplate jdbcTemplate,
            AgentRepository agentRepository,
            CurrentUser currentUser) {

        this.propertyRepository = propertyRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.agentRepository = agentRepository;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public boolean hasAgentProfile() {
        return agentRepository.existsByUser_UserId(currentUser.id());
    }

    private Agent requireCurrentAgent() {
        return agentRepository.findByUser_UserId(currentUser.id())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Create an agent profile before adding a property."
                ));
    }

    @Transactional(readOnly = true)
    public List<Property> getAllProperties() {
        return propertyRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Property> getPropertiesByOwner(Long ownerId) {
        return propertyRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId);
    }

    @Transactional(readOnly = true)
    public Property getPropertyById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid property ID.");
        }

        return propertyRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Property not found."));
    }

    public Property createProperty(PropertyForm form, Long ownerId) {
        Agent agent = requireCurrentAgent();
        Long signedInUserId = agent.getUser().getUserId();

        if (!signedInUserId.equals(ownerId)) {
            throw new IllegalArgumentException(
                    "You can only create listings for your own account."
            );
        }

        validate(form);

        Property property = new Property();
        copyAllowedFields(form, property);

        // Ownership and agent assignment come from the signed-in account.
        property.setOwnerId(signedInUserId);
        property.setAgentId(agent.getAgentId());
        property.setStatus("AVAILABLE");

        return propertyRepository.save(property);
    }

    public Property updateProperty(
            Long id,
            PropertyForm form,
            Long ownerId) {

        validate(form);
        requireExistingUser(ownerId, "Owner");

        Property existing = getPropertyById(id);

        if (!existing.getOwnerId().equals(ownerId)) {
            throw new IllegalArgumentException(
                    "You can only edit your own property listings."
            );
        }

        if ("SOLD".equals(existing.getStatus()) &&
                !"SALE".equals(form.getListingType())) {

            throw new IllegalArgumentException(
                    "Change the status to AVAILABLE or UNAVAILABLE " +
                            "before changing this listing to RENT."
            );
        }

        if ("RENTED".equals(existing.getStatus()) &&
                !"RENT".equals(form.getListingType())) {

            throw new IllegalArgumentException(
                    "Change the status to AVAILABLE or UNAVAILABLE " +
                            "before changing this listing to SALE."
            );
        }

        // Does not change the existing owner or assigned agent.
        copyAllowedFields(form, existing);

        return propertyRepository.save(existing);
    }

    public Property changePropertyStatus(
            Long propertyId,
            Long ownerId,
            String status) {

        requireExistingUser(ownerId, "Owner");

        Property property = getPropertyById(propertyId);

        if (!property.getOwnerId().equals(ownerId)) {
            throw new IllegalArgumentException(
                    "You can only change the status of your own listings."
            );
        }

        if (status == null ||
                !List.of(
                        "AVAILABLE",
                        "SOLD",
                        "RENTED",
                        "UNAVAILABLE"
                ).contains(status)) {

            throw new IllegalArgumentException(
                    "Choose a valid listing status."
            );
        }

        if ("SOLD".equals(status) &&
                !"SALE".equals(property.getListingType())) {

            throw new IllegalArgumentException(
                    "Only sale listings can be marked SOLD."
            );
        }

        if ("RENTED".equals(status) &&
                !"RENT".equals(property.getListingType())) {

            throw new IllegalArgumentException(
                    "Only rental listings can be marked RENTED."
            );
        }

        property.setStatus(status);

        return propertyRepository.save(property);
    }

    /*
     * Returns true if the property was deleted.
     * Returns false if it was marked UNAVAILABLE because
     * other records reference it.
     */
    public boolean deleteProperty(Long id, Long ownerId) {
        requireExistingUser(ownerId, "Owner");
        Property property = getPropertyById(id);

        if (ownerId == null ||
                !property.getOwnerId().equals(ownerId)) {

            throw new IllegalArgumentException(
                    "You can only delete your own property listings."
            );
        }

        long inquiries = countReferences("inquiries", id);
        long favorites = countReferences("favorites", id);
        long reviews = countReferences("reviews", id);

        if (inquiries > 0 || favorites > 0 || reviews > 0) {
            property.setStatus("UNAVAILABLE");
            propertyRepository.save(property);

            return false;
        }

        try {
            propertyRepository.delete(property);
            propertyRepository.flush();

            return true;
        } catch (DataAccessException ex) {
            throw new IllegalArgumentException(
                    "This listing cannot be deleted because another " +
                            "record references it."
            );
        }
    }

    private long countReferences(String table, Long propertyId) {
        // Only fixed table names are passed to this method.
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM public." + table +
                        " WHERE property_id = ?",
                Long.class,
                propertyId
        );

        return count == null ? 0 : count;
    }

    private void requireExistingUser(Long userId, String label) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid " + label.toLowerCase() + " ID."
            );
        }

        List<Boolean> activeStates = jdbcTemplate.queryForList(
                "SELECT is_active FROM public.users WHERE user_id = ?",
                Boolean.class,
                userId
        );

        if (activeStates.isEmpty()) {
            throw new IllegalArgumentException(
                    label + " does not exist."
            );
        }

        if (!Boolean.TRUE.equals(activeStates.get(0))) {
            throw new IllegalArgumentException(
                    label + " account is inactive."
            );
        }
    }

    private void copyAllowedFields(
            PropertyForm form,
            Property property) {

        property.setTitle(form.getTitle().trim());
        property.setDescription(form.getDescription().trim());
        property.setPropertyType(form.getPropertyType());
        property.setListingType(form.getListingType());
        property.setLocation(form.getLocation().trim());
        property.setPrice(form.getPrice());
        property.setBedrooms(form.getBedrooms());
        property.setBathrooms(form.getBathrooms());
        property.setAreaSqft(form.getAreaSqft());

        property.setImagePath(
                form.getImagePath() == null ||
                        form.getImagePath().isBlank()
                        ? null
                        : form.getImagePath().trim()
        );
    }

    private void validate(PropertyForm p) {
        if (p == null) {
            throw new IllegalArgumentException(
                    "Property form is required."
            );
        }

        if (p.getTitle() == null || p.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title is required.");
        }

        if (p.getTitle().trim().length() > 180) {
            throw new IllegalArgumentException(
                    "Title must be 180 characters or fewer."
            );
        }

        if (p.getDescription() == null ||
                p.getDescription().isBlank()) {

            throw new IllegalArgumentException(
                    "Description is required."
            );
        }

        if (p.getDescription().trim().length() > 10000) {
            throw new IllegalArgumentException(
                    "Description must be 10,000 characters or fewer."
            );
        }

        if (p.getLocation() == null || p.getLocation().isBlank()) {
            throw new IllegalArgumentException(
                    "Location is required."
            );
        }

        if (p.getLocation().trim().length() > 200) {
            throw new IllegalArgumentException(
                    "Location must be 200 characters or fewer."
            );
        }

        if (p.getPropertyType() == null ||
                !List.of(
                        "HOUSE",
                        "APARTMENT",
                        "LAND",
                        "COMMERCIAL"
                ).contains(p.getPropertyType())) {

            throw new IllegalArgumentException(
                    "Choose a valid property type."
            );
        }

        if (p.getListingType() == null ||
                !List.of("SALE", "RENT").contains(p.getListingType())) {

            throw new IllegalArgumentException(
                    "Choose SALE or RENT."
            );
        }

        if (p.getPrice() == null ||
                p.getPrice().compareTo(BigDecimal.ZERO) < 0 ||
                p.getPrice().compareTo(MAX_PRICE) > 0) {

            throw new IllegalArgumentException(
                    "Price must be between 0 and " +
                            "9,999,999,999,999.99."
            );
        }

        if (p.getPrice().scale() > 2) {
            throw new IllegalArgumentException(
                    "Price can have at most 2 decimal places."
            );
        }

        if (p.getAreaSqft() == null ||
                p.getAreaSqft().compareTo(BigDecimal.ZERO) <= 0 ||
                p.getAreaSqft().compareTo(MAX_AREA) > 0) {

            throw new IllegalArgumentException(
                    "Area must be greater than 0 and fit the database range."
            );
        }

        if (p.getAreaSqft().scale() > 2) {
            throw new IllegalArgumentException(
                    "Area can have at most 2 decimal places."
            );
        }

        if (p.getBedrooms() != null && p.getBedrooms() < 0) {
            throw new IllegalArgumentException(
                    "Bedrooms cannot be negative."
            );
        }

        if (p.getBathrooms() != null && p.getBathrooms() < 0) {
            throw new IllegalArgumentException(
                    "Bathrooms cannot be negative."
            );
        }

        if (p.getImagePath() != null &&
                p.getImagePath().length() > 500) {

            throw new IllegalArgumentException(
                    "Image path must be 500 characters or fewer."
            );
        }
    }
}