package com.example.real_estate_property_listings_portal.common;

import com.example.real_estate_property_listings_portal.agent.controller.AgentPageController;
import com.example.real_estate_property_listings_portal.agent.repository.AgentRepository;
import com.example.real_estate_property_listings_portal.inquiry.controller.InquiryController;
import com.example.real_estate_property_listings_portal.property.controller.PropertyController;
import com.example.real_estate_property_listings_portal.review.controller.ReviewController;
import com.example.real_estate_property_listings_portal.user.controller.UserController;
import com.example.real_estate_property_listings_portal.user.security.CurrentUser;
import com.example.real_estate_property_listings_portal.user.security.PortalPrincipal;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(assignableTypes = {
        UserController.class,
        PropertyController.class,
        InquiryController.class,
        ReviewController.class,
        AgentPageController.class
})
public class ProfileMenuAdvice {

    private final CurrentUser currentUser;
    private final AgentRepository agentRepository;

    public ProfileMenuAdvice(
            CurrentUser currentUser,
            AgentRepository agentRepository) {

        this.currentUser = currentUser;
        this.agentRepository = agentRepository;
    }

    public static class ProfileDetails {

        private final String name;
        private final String email;
        private final boolean agent;

        public ProfileDetails(
                String name,
                String email,
                boolean agent) {

            this.name = name;
            this.email = email;
            this.agent = agent;
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public boolean isAgent() {
            return agent;
        }
    }

    @ModelAttribute("profileMenuUser")
    public ProfileDetails profileMenuUser() {

        var authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof PortalPrincipal)) {
            return null;
        }

        var user = currentUser.requireUser();

        boolean hasAgentProfile =
                agentRepository.existsByUser_UserId(user.getUserId());

        return new ProfileDetails(
                user.getName(),
                user.getEmail(),
                hasAgentProfile
        );
    }
}