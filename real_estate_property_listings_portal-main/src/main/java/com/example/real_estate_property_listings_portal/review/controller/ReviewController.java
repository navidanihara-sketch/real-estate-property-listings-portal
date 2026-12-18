package com.example.real_estate_property_listings_portal.review.controller;

import com.example.real_estate_property_listings_portal.review.model.Review;
import com.example.real_estate_property_listings_portal.review.model.ReviewForm;
import com.example.real_estate_property_listings_portal.review.service.ReviewService;
import com.example.real_estate_property_listings_portal.user.security.CurrentUser;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.real_estate_property_listings_portal.user.security.PortalPrincipal;
import org.springframework.security.core.Authentication;

@Controller
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final CurrentUser currentUser;

    public ReviewController(
            ReviewService reviewService,
            CurrentUser currentUser) {

        this.reviewService = reviewService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public String getAllReviews(
            @RequestParam(required = false) Long propertyId,
            @RequestParam(required = false) Long agentId,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        boolean signedIn =
                authentication != null
                        && authentication.isAuthenticated()
                        && authentication.getPrincipal() instanceof PortalPrincipal;

        // Without a target, this page shows the user's own reviews.
        if (propertyId == null && agentId == null && !signedIn) {
            return "redirect:/users/login";
        }

        model.addAttribute(
                "currentUserId",
                signedIn ? currentUser.id() : null
        );

        try {
            if (propertyId != null && agentId != null) {
                throw new IllegalArgumentException(
                        "Choose either a property or an agent, not both."
                );
            }

            if (propertyId != null) {
                model.addAttribute(
                        "reviews",
                        reviewService.getPropertyReviews(propertyId)
                );

            } else if (agentId != null) {
                model.addAttribute(
                        "reviews",
                        reviewService.getAgentReviews(agentId)
                );

            } else {
                model.addAttribute(
                        "reviews",
                        reviewService.getMyReviews()
                );
            }

            return "review/reviews";

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );

            return "redirect:/properties";
        }
    }
    @GetMapping("/add")
    public String showAddReviewForm(
            @RequestParam(required = false) Long propertyId,
            @RequestParam(required = false) Long agentId,
            Model model) {

        currentUser.id();

        if (propertyId != null && agentId != null) {
            throw new IllegalArgumentException(
                    "Choose either a property or an agent, not both."
            );
        }

        ReviewForm form = new ReviewForm();

        if (propertyId != null) {
            // Also checks that the property exists.
            reviewService.getPropertyReviews(propertyId);
            form.setPropertyId(propertyId);

        } else if (agentId != null) {
            // Also checks that the agent exists.
            reviewService.getAgentReviews(agentId);
            form.setAgentId(agentId);
        }

        model.addAttribute("review", form);

        return "review/add-review";
    }

    @PostMapping("/add")
    public String addReview(
            @ModelAttribute("review") ReviewForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        currentUser.id();

        if (bindingResult.hasErrors()) {
            model.addAttribute(
                    "errorMessage",
                    "Enter valid numeric IDs and select a rating from 1 to 5."
            );
            return "review/add-review";
        }

        try {
            reviewService.createReview(form);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Review submitted successfully."
            );

            return "redirect:/reviews";

        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "review/add-review";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditReviewForm(
            @PathVariable Long id,
            Model model) {

        Review review = reviewService.getMyReview(id);

        ReviewForm form = new ReviewForm();
        form.setPropertyId(review.getPropertyId());
        form.setAgentId(review.getAgentId());
        form.setRating(review.getRating());
        form.setComment(review.getComment());

        model.addAttribute("review", form);
        model.addAttribute("reviewId", id);

        return "review/edit-review";
    }

    @PostMapping("/update/{id}")
    public String updateReview(
            @PathVariable Long id,
            @ModelAttribute("review") ReviewForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Check ownership even when the submitted fields are invalid.
        reviewService.getMyReview(id);
        model.addAttribute("reviewId", id);

        if (bindingResult.hasErrors()) {
            model.addAttribute(
                    "errorMessage",
                    "Select a valid rating from 1 to 5."
            );
            return "review/edit-review";
        }

        try {
            reviewService.updateReview(id, form);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Review updated successfully."
            );

            return "redirect:/reviews";

        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "review/edit-review";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteReview(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        reviewService.deleteReview(id);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Review deleted successfully."
        );

        return "redirect:/reviews";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleInvalidRequest(
            IllegalArgumentException ex,
            RedirectAttributes redirectAttributes) {

        redirectAttributes.addFlashAttribute(
                "errorMessage",
                ex.getMessage()
        );

        return "redirect:/reviews";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDatabaseConflict(
            DataIntegrityViolationException ex,
            RedirectAttributes redirectAttributes) {

        redirectAttributes.addFlashAttribute(
                "errorMessage",
                "The review could not be saved or deleted because related "
                        + "data changed. Refresh the page and try again."
        );

        return "redirect:/reviews";
    }
}