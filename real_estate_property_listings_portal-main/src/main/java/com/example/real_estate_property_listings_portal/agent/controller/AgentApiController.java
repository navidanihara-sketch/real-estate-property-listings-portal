package com.example.real_estate_property_listings_portal.agent.controller;

import com.example.real_estate_property_listings_portal.agent.dto.AgentRequest;
import com.example.real_estate_property_listings_portal.agent.dto.AgentResponse;
import com.example.real_estate_property_listings_portal.agent.service.AgentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/agents")
public class AgentApiController {

    private final AgentService service;

    public AgentApiController(AgentService service) {
        this.service = service;
    }

    @GetMapping
    public AgentService.AgentPage search(
            @RequestParam(name = "keyword", defaultValue = "") String keyword,
            @RequestParam(name = "minExperience", defaultValue = "0") int minExperience,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size
    ) {
        return service.search(keyword, minExperience, page, size);
    }

    @GetMapping("/me")
    public AgentResponse myProfile() {
        return service.getMyProfile();
    }

    @GetMapping("/{id}")
    public AgentResponse getAgent(@PathVariable("id") Long id) {
        return service.getAgent(id);
    }

    @PostMapping
    public ResponseEntity<AgentResponse> create(
            @Valid @RequestBody AgentRequest request
    ) {
        AgentResponse created = service.createProfile(request);

        return ResponseEntity
                .created(URI.create("/api/agents/" + created.agentId()))
                .body(created);
    }

    @PutMapping("/{id}")
    public AgentResponse update(
            @PathVariable("id") Long id,
            @Valid @RequestBody AgentRequest request
    ) {
        return service.updateProfile(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.deleteProfile(id);
        return ResponseEntity.noContent().build();
    }
}