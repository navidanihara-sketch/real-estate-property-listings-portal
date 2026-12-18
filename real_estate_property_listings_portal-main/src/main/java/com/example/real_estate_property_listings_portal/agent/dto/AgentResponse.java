package com.example.real_estate_property_listings_portal.agent.dto;

import com.example.real_estate_property_listings_portal.agent.model.Agent;

public record AgentResponse(
        Long agentId,
        String displayName,
        String agencyName,
        String businessPhone,
        String businessEmail,
        String address,
        String bio,
        Integer experienceYears
) {

    public static AgentResponse from(Agent agent) {
        return new AgentResponse(
                agent.getAgentId(),
                agent.getUser().getName(),
                agent.getAgencyName(),
                agent.getBusinessPhone(),
                agent.getBusinessEmail(),
                agent.getAddress(),
                agent.getBio(),
                agent.getExperienceYears()
        );
    }
}