package com.example.real_estate_property_listings_portal.agent.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Locale;

public record AgentRequest(

        @Size(max = 150, message = "Agency name must be at most 150 characters.")
        String agencyName,

        @Size(max = 30, message = "Business phone must be at most 30 characters.")
        String businessPhone,

        @Email(message = "Enter a valid business email.")
        @Size(max = 254, message = "Business email must be at most 254 characters.")
        String businessEmail,

        @Size(max = 300, message = "Address must be at most 300 characters.")
        String address,

        @Size(max = 10000, message = "Biography must be at most 10,000 characters.")
        String bio,

        @NotNull(message = "Experience is required.")
        @Min(value = 0, message = "Experience cannot be negative.")
        Integer experienceYears
) {

    public AgentRequest {
        agencyName = normalize(agencyName);
        businessPhone = normalize(businessPhone);
        businessEmail = normalize(businessEmail);
        address = normalize(address);
        bio = normalize(bio);

        if (businessEmail != null) {
            businessEmail = businessEmail.toLowerCase(Locale.ROOT);
        }
    }

    private static String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.strip();
    }
}