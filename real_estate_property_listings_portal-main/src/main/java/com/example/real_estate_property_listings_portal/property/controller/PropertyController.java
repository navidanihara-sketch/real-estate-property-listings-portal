package com.example.real_estate_property_listings_portal.property.controller;

import com.example.real_estate_property_listings_portal.property.model.Property;
import com.example.real_estate_property_listings_portal.property.model.PropertyForm;
import com.example.real_estate_property_listings_portal.property.service.PropertyService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.real_estate_property_listings_portal.user.security.CurrentUser;

import com.example.real_estate_property_listings_portal.user.security.PortalPrincipal;
import org.springframework.security.core.Authentication;

@Controller
@RequestMapping("/properties")
public class PropertyController {

    private final PropertyService propertyService;
    private final CurrentUser currentUser;

    public PropertyController(
            PropertyService propertyService,
            CurrentUser currentUser) {

        this.propertyService = propertyService;
        this.currentUser = currentUser;
    }
    @GetMapping
    public String listProperties(
            Model model,
            Authentication authentication) {

        boolean signedIn =
                authentication != null
                        && authentication.isAuthenticated()
                        && authentication.getPrincipal() instanceof PortalPrincipal;

        model.addAttribute(
                "properties",
                propertyService.getAllProperties()
        );

        model.addAttribute("signedIn", signedIn);

        model.addAttribute(
                "currentOwnerId",
                signedIn ? currentUser.id() : null
        );

        model.addAttribute(
                "hasAgentProfile",
                signedIn && propertyService.hasAgentProfile()
        );

        return "property/list";
    }

    @GetMapping("/new")
    public String showCreateForm(
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!propertyService.hasAgentProfile()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Create an agent profile before adding a property."
            );

            return "redirect:/properties";
        }

        model.addAttribute("property", new PropertyForm());
        model.addAttribute("formAction", "/properties");
        model.addAttribute("pageTitle", "Add Property");

        return "property/form";
    }
    @PostMapping
    public String createProperty(
            @ModelAttribute("property") PropertyForm property,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        validateForm(property, bindingResult);

        if (bindingResult.hasErrors()) {
            prepareForm(model, "/properties", "Add Property");
            return "property/form";
        }

        try {
            propertyService.createProperty(property, currentUser.id());

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Property listing created successfully."
            );

            return "redirect:/properties";

        } catch (IllegalArgumentException ex) {

            addServiceError(bindingResult, ex.getMessage());
            model.addAttribute("errorMessage", ex.getMessage());

            prepareForm(model, "/properties", "Add Property");

            return "property/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            Property property = propertyService.getPropertyById(id);

            if (!property.getOwnerId().equals(currentUser.id())) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "You can only edit your own property listings."
                );

                return "redirect:/properties";
            }

            model.addAttribute(
                    "property",
                    PropertyForm.fromProperty(property)
            );

            model.addAttribute(
                    "formAction",
                    "/properties/" + id + "/edit"
            );

            model.addAttribute("pageTitle", "Edit Property");

            return "property/form";

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );

            return "redirect:/properties";
        }
    }

    @PostMapping("/{id}/edit")
    public String updateProperty(
            @PathVariable Long id,
            @ModelAttribute("property") PropertyForm property,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        validateForm(property, bindingResult);

        String action = "/properties/" + id + "/edit";

        if (bindingResult.hasErrors()) {
            prepareForm(model, action, "Edit Property");
            return "property/form";
        }

        try {
            propertyService.updateProperty(
                    id,
                    property,
                    currentUser.id()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Property listing updated successfully."
            );

            return "redirect:/properties";

        } catch (IllegalArgumentException ex) {

            addServiceError(bindingResult, ex.getMessage());
            model.addAttribute("errorMessage", ex.getMessage());

            prepareForm(model, action, "Edit Property");

            return "property/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteProperty(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            boolean deleted = propertyService.deleteProperty(
                    id,
                    currentUser.id()
            );

            if (deleted) {
                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "Property listing deleted."
                );
            } else {
                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "This listing has related inquiries, favorites, " +
                                "or reviews, so it was marked UNAVAILABLE " +
                                "instead of deleted."
                );
            }

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/properties";
    }

    private void prepareForm(
            Model model,
            String action,
            String title) {

        model.addAttribute("formAction", action);
        model.addAttribute("pageTitle", title);
    }

    private void validateForm(
            PropertyForm p,
            BindingResult errors) {

        if (p.getTitle() == null || p.getTitle().isBlank()) {
            errors.rejectValue(
                    "title", "required", "Title is required."
            );
        } else if (p.getTitle().trim().length() > 180) {
            errors.rejectValue(
                    "title", "length",
                    "Title must be 180 characters or fewer."
            );
        }

        if (p.getDescription() == null ||
                p.getDescription().isBlank()) {

            errors.rejectValue(
                    "description", "required",
                    "Description is required."
            );

        } else if (p.getDescription().trim().length() > 10000) {

            errors.rejectValue(
                    "description", "length",
                    "Description must be 10,000 characters or fewer."
            );
        }

        if (p.getLocation() == null || p.getLocation().isBlank()) {
            errors.rejectValue(
                    "location", "required", "Location is required."
            );
        } else if (p.getLocation().trim().length() > 200) {
            errors.rejectValue(
                    "location", "length",
                    "Location must be 200 characters or fewer."
            );
        }

        if (p.getImagePath() != null &&
                p.getImagePath().length() > 500) {

            errors.rejectValue(
                    "imagePath", "length",
                    "Image path must be 500 characters or fewer."
            );
        }

        if (p.getPrice() != null &&
                (p.getPrice().signum() < 0 ||
                        p.getPrice().compareTo(
                                new java.math.BigDecimal("9999999999999.99")
                        ) > 0)) {

            errors.rejectValue(
                    "price", "range",
                    "Price must be between 0 and 9,999,999,999,999.99."
            );
        }

        if (p.getAreaSqft() != null &&
                (p.getAreaSqft().signum() <= 0 ||
                        p.getAreaSqft().compareTo(
                                new java.math.BigDecimal("999999999999.99")
                        ) > 0)) {

            errors.rejectValue(
                    "areaSqft", "range",
                    "Area must be greater than 0 and fit the database range."
            );
        }

        if (p.getBedrooms() != null && p.getBedrooms() < 0) {
            errors.rejectValue(
                    "bedrooms", "range",
                    "Bedrooms cannot be negative."
            );
        }

        if (p.getBathrooms() != null && p.getBathrooms() < 0) {
            errors.rejectValue(
                    "bathrooms", "range",
                    "Bathrooms cannot be negative."
            );
        }
    }

    private void addServiceError(
            BindingResult errors,
            String message) {

        if (message == null) {
            return;
        }

        String field = null;
        String lower = message.toLowerCase();

        if (lower.contains("title")) {
            field = "title";
        } else if (lower.contains("description")) {
            field = "description";
        } else if (lower.contains("location")) {
            field = "location";
        } else if (lower.contains("price")) {
            field = "price";
        } else if (lower.contains("area")) {
            field = "areaSqft";
        } else if (lower.contains("bedroom")) {
            field = "bedrooms";
        } else if (lower.contains("bathroom")) {
            field = "bathrooms";
        } else if (lower.contains("image path")) {
            field = "imagePath";
        } else if (lower.contains("property type")) {
            field = "propertyType";
        } else if (lower.contains("listing type") ||
                lower.contains("choose sale")) {
            field = "listingType";
        }

        if (field != null && errors.getFieldError(field) == null) {
            errors.rejectValue(field, "invalid", message);
        }
    }
    @PostMapping("/{id}/status")
    public String changePropertyStatus(
            @PathVariable("id") Long id,
            @RequestParam("status") String status,
            RedirectAttributes redirectAttributes) {

        try {
            propertyService.changePropertyStatus(
                    id,
                    currentUser.id(),
                    status
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Property status updated successfully."
            );

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/properties";
    }
}