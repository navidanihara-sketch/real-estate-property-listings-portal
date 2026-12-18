package com.example.real_estate_property_listings_portal.inquiry.controller;

import com.example.real_estate_property_listings_portal.inquiry.service.InquiryService;
import com.example.real_estate_property_listings_portal.user.security.CurrentUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;

@Controller
@RequestMapping("/inquiries")
public class InquiryController {

    private final InquiryService inquiryService;

    private final CurrentUser currentUser;
    public InquiryController(InquiryService inquiryService, CurrentUser currentUser) {
        this.inquiryService = inquiryService;
        this.currentUser = currentUser;
    }

    // Display the inquiry submission form.
    @GetMapping("/new")
    public String showInquiryForm(
            @RequestParam(value = "propertyId", required = false)
            Long propertyId,
            @RequestParam(value = "type", defaultValue = "GENERAL")
            String type,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            inquiryService.validateSelectedProperty(propertyId);

            if (!"GENERAL".equals(type) && !"VIEWING".equals(type)) {
                throw new IllegalArgumentException(
                        "Please choose a valid inquiry type."
                );
            }

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );

            return "redirect:/properties";
        }

        model.addAttribute("propertyId", propertyId);
        model.addAttribute("type", type);

        return "inquiry/create";
    }

    // Submit a general inquiry.
    @PostMapping
    public String submitInquiry(
            @RequestParam("propertyId") Long propertyId,
            @RequestParam("message") String message,
            @RequestParam(value = "type", defaultValue = "GENERAL") String type,
            @RequestParam(value = "requestedViewingAt", required = false)
            String requestedViewingAt,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            if ("VIEWING".equals(type)) {
                if (requestedViewingAt == null
                        || requestedViewingAt.isBlank()) {
                    throw new IllegalArgumentException(
                            "Please select a viewing date and time."
                    );
                }

                OffsetDateTime viewingTime;

                try {
                    viewingTime = LocalDateTime.parse(requestedViewingAt)
                            .atZone(ZoneId.of("Asia/Colombo"))
                            .toOffsetDateTime();
                } catch (DateTimeParseException exception) {
                    throw new IllegalArgumentException(
                            "Please enter a valid viewing date and time."
                    );
                }

                inquiryService.createGeneralInquiry(
                        currentUser.id(),
                        propertyId,
                        message,
                        viewingTime
                );

            } else if ("GENERAL".equals(type)) {
                inquiryService.createGeneralInquiry(
                        currentUser.id(),
                        propertyId,
                        message
                );

            } else {
                throw new IllegalArgumentException("Invalid inquiry type.");
            }

        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", exception.getMessage());
            model.addAttribute("propertyId", propertyId);
            model.addAttribute("message", message);
            model.addAttribute("type", type);
            model.addAttribute("requestedViewingAt", requestedViewingAt);

            return "inquiry/create";
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Your inquiry was sent successfully!"
        );

        return "redirect:/inquiries/my";
    }

    // Display the buyer's inquiries.
    @GetMapping("/my")
    public String showMyInquiries(Model model) {
        model.addAttribute(
                "inquiries",
                inquiryService.getInquiriesByBuyer(currentUser.id())
        );

        return "inquiry/my-inquiries";
    }

    // Cancel an inquiry after service validation.
    @PostMapping("/{inquiryId}/cancel")
    public String cancelInquiry(
            @PathVariable("inquiryId") Long inquiryId,
            RedirectAttributes redirectAttributes
    ) {
        try {
            inquiryService.cancelInquiry(inquiryId, currentUser.id());

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your inquiry was cancelled."
            );
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/inquiries/my";
    }

    // Display inquiries for properties assigned to the agent.
    @GetMapping("/agent")
    public String showAgentInquiries(Model model) {
        model.addAttribute(
                "inquiries",
                inquiryService.getInquiriesByAgent(currentUser.id())
        );

        return "inquiry/agent-inquiries";
    }

    // Save the agent's reply after service validation.
    @PostMapping("/{inquiryId}/reply")
    public String replyToInquiry(
            @PathVariable("inquiryId") Long inquiryId,
            @RequestParam("responseMessage") String responseMessage,
            RedirectAttributes redirectAttributes
    ) {
        try {
            inquiryService.replyToInquiry(
                    inquiryId,
                    currentUser.id(),
                    responseMessage
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Reply sent successfully."
            );
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/inquiries/agent";
    }
    @PostMapping("/{inquiryId}/viewing-response")
    public String respondToViewingRequest(
            @PathVariable("inquiryId") Long inquiryId,
            @RequestParam("decision") String decision,
            @RequestParam(value = "responseMessage", required = false)
            String responseMessage,
            RedirectAttributes redirectAttributes
    ) {
        try {
            if (!"APPROVE".equals(decision)
                    && !"REJECT".equals(decision)) {
                throw new IllegalArgumentException("Invalid decision.");
            }

            boolean approved = "APPROVE".equals(decision);

            inquiryService.respondToViewingRequest(
                    inquiryId,
                    currentUser.id(),
                    approved,
                    responseMessage
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    approved
                            ? "Viewing request approved."
                            : "Viewing request rejected."
            );

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/inquiries/agent";
    }
    @PostMapping("/{inquiryId}/complete")
    public String completeViewingRequest(
            @PathVariable("inquiryId") Long inquiryId,
            RedirectAttributes redirectAttributes
    ) {
        try {
            inquiryService.completeViewingRequest(
                    inquiryId,
                    currentUser.id()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Viewing marked as completed."
            );

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/inquiries/agent";
    }
}