package com.example.real_estate_property_listings_portal.agent.service;

import com.example.real_estate_property_listings_portal.agent.dto.AgentRequest;
import com.example.real_estate_property_listings_portal.agent.dto.AgentResponse;
import com.example.real_estate_property_listings_portal.agent.model.Agent;
import com.example.real_estate_property_listings_portal.agent.repository.AgentRepository;
import com.example.real_estate_property_listings_portal.user.security.CurrentUser;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class AgentService {

    private final AgentRepository repository;
    private final CurrentUser currentUser;
    private final JdbcTemplate jdbcTemplate;

    public AgentService(
            AgentRepository repository,
            CurrentUser currentUser,
            JdbcTemplate jdbcTemplate
    ) {
        this.repository = repository;
        this.currentUser = currentUser;
        this.jdbcTemplate = jdbcTemplate;
    }

    public record AgentPage(
            List<AgentResponse> content,
            int page,
            int size,
            long totalElements,
            int totalPages
    ) {
    }

    public AgentPage search(
            String keyword,
            int minExperience,
            int page,
            int size
    ) {
        currentUser.requireUser();

        String searchTerm = keyword == null
                ? ""
                : keyword.strip().toLowerCase(Locale.ROOT);

        if (searchTerm.length() > 200) {
            throw new IllegalArgumentException(
                    "Search text must be at most 200 characters."
            );
        }

        if (minExperience < 0) {
            throw new IllegalArgumentException(
                    "Minimum experience cannot be negative."
            );
        }

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page must be non-negative and size must be between 1 and 100."
            );
        }

        var results = repository.search(
                searchTerm,
                minExperience,
                PageRequest.of(page, size, Sort.by("agentId").ascending())
        );

        return new AgentPage(
                results.getContent().stream()
                        .map(AgentResponse::from)
                        .toList(),
                results.getNumber(),
                results.getSize(),
                results.getTotalElements(),
                results.getTotalPages()
        );
    }

    public AgentResponse getAgent(Long id) {
        currentUser.requireUser();
        Agent agent = findAgent(id);

        if (!agent.getUser().isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Agent profile not found."
            );
        }

        return AgentResponse.from(agent);
    }

    public AgentResponse getMyProfile() {
        Agent agent = repository.findByUser_UserId(currentUser.id())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "You have not created an agent profile yet."
                ));

        return AgentResponse.from(agent);
    }

    @Transactional
    public AgentResponse createProfile(AgentRequest request) {
        var user = currentUser.requireUser();

        if (repository.existsByUser_UserId(user.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You already have an agent profile. Edit your existing profile."
            );
        }

        Agent agent = new Agent();
        agent.setUser(user);
        applyChanges(agent, request);

        return AgentResponse.from(repository.saveAndFlush(agent));
    }

    @Transactional
    public AgentResponse updateProfile(Long id, AgentRequest request) {
        Agent agent = requireOwnedAgent(id);
        applyChanges(agent, request);

        return AgentResponse.from(repository.saveAndFlush(agent));
    }

    @Transactional
    public void deleteProfile(Long id) {
        Agent agent = requireOwnedAgent(id);

        Boolean referenced = jdbcTemplate.queryForObject("""
                SELECT
                    EXISTS (
                        SELECT 1 FROM public.properties WHERE agent_id = ?
                    )
                    OR EXISTS (
                        SELECT 1 FROM public.reviews WHERE agent_id = ?
                    )
                """, Boolean.class, id, id);

        if (Boolean.TRUE.equals(referenced)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This profile cannot be deleted because properties or reviews reference it."
            );
        }

        repository.delete(agent);
        repository.flush();
    }

    private Agent requireOwnedAgent(Long id) {
        Long userId = currentUser.id();
        Agent agent = findAgent(id);

        if (!agent.getUser().getUserId().equals(userId)) {
            throw new AccessDeniedException(
                    "You can only change your own agent profile."
            );
        }

        return agent;
    }

    private Agent findAgent(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Agent ID must be positive.");
        }

        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Agent profile not found."
                ));
    }

    private void applyChanges(Agent agent, AgentRequest request) {
        agent.setAgencyName(request.agencyName());
        agent.setBusinessPhone(request.businessPhone());
        agent.setBusinessEmail(request.businessEmail());
        agent.setAddress(request.address());
        agent.setBio(request.bio());
        agent.setExperienceYears(request.experienceYears());
    }
}