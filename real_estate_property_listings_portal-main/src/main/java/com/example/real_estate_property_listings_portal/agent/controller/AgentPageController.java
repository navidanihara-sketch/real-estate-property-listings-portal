package com.example.real_estate_property_listings_portal.agent.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AgentPageController {

    @GetMapping("/agents")
    public String agents() {
        return "agent/agents";
    }
}