package com.example.real_estate_property_listings_portal.inquiry.service;

import com.example.real_estate_property_listings_portal.common.enums.inquiryType;
import com.example.real_estate_property_listings_portal.inquiry.model.Inquiry;
import com.example.real_estate_property_listings_portal.inquiry.repository.InquiryRepository;
import com.example.real_estate_property_listings_portal.inquiry.repository.PropertyLookupRepository;
import com.example.real_estate_property_listings_portal.common.enums.inquiryStatus;

import org.springframework.stereotype.Service;
import java.time.OffsetDateTime;

import java.util.List;

@Service
public class InquiryService {
    private final InquiryRepository inquiryRepository;
    private final PropertyLookupRepository propertyLookupRepository;

    public InquiryService(
            InquiryRepository inquiryRepository,
            PropertyLookupRepository propertyLookupRepository) {

        this.inquiryRepository = inquiryRepository;
        this.propertyLookupRepository = propertyLookupRepository;
    }

    public Inquiry createGeneralInquiry(long buyerId, long propertyId, String message){
        if(buyerId <=0){
            throw new IllegalArgumentException("Enter a valid buyer ID");
        }
        if (propertyId <=0){
            throw new IllegalArgumentException("A valid property ID is required");
        }
        if (message == null || message.isBlank()){
            throw new IllegalArgumentException("Inquire message required");
        }

        Inquiry inquiry = new Inquiry(
                buyerId,
                propertyId,
                message.trim()
        );
        if (!propertyLookupRepository.existsById(propertyId)) {
            throw new IllegalArgumentException("Property not found.");
        }

        inquiry.setInquiryType(inquiryType.GENERAL);

        return inquiryRepository.save(inquiry);
    }
    public List<Inquiry> getInquiriesByBuyer(Long buyerId) {
        if (buyerId == null || buyerId <= 0) {
            throw new IllegalArgumentException("A valid buyer ID is required");
        }

        return inquiryRepository.findByBuyerIdOrderByCreatedAtDesc(buyerId);
    }
    public void cancelInquiry(Long inquiryId, Long buyerId) {

        if (inquiryId == null || inquiryId <= 0) {
            throw new IllegalArgumentException("A valid inquiry ID is required.");
        }

        if (buyerId == null || buyerId <= 0) {
            throw new IllegalArgumentException("A valid buyer ID is required.");
        }

        Inquiry inquiry = inquiryRepository.findById(inquiryId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Inquiry not found.")
                );

        if (!buyerId.equals(inquiry.getBuyerId())) {
            throw new IllegalArgumentException(
                    "You can only cancel your own inquiries."
            );
        }

        if (inquiry.getStatus() != inquiryStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending inquiries can be cancelled."
            );
        }

        inquiry.setStatus(inquiryStatus.CANCELLED);

        inquiryRepository.save(inquiry);
    }
    public Inquiry replyToInquiry(
            Long inquiryId,
            Long agentUserId,
            String responseMessage
    ) {
        // 1. Validate the input
        if (inquiryId == null || inquiryId <= 0) {
            throw new IllegalArgumentException("Invalid inquiry ID.");
        }

        if (agentUserId == null || agentUserId <= 0) {
            throw new IllegalArgumentException("Invalid agent user ID.");
        }

        if (responseMessage == null || responseMessage.isBlank()) {
            throw new IllegalArgumentException("Reply cannot be empty.");
        }

        // 2. Find the inquiry
        Inquiry inquiry = inquiryRepository.findById(inquiryId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Inquiry not found.")
                );

        // 3. Verify that this agent is assigned to the property
        if (!propertyLookupRepository.isAssignedAgent(
                inquiry.getPropertyId(), agentUserId)) {
            throw new IllegalArgumentException(
                    "You can only reply to inquiries for your assigned properties."
            );
        }

        // 4. Check the inquiry type and status
        if (inquiry.getInquiryType() != inquiryType.GENERAL) {
            throw new IllegalArgumentException(
                    "This action is only available for general inquiries."
            );
        }

        if (inquiry.getStatus() != inquiryStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending inquiries can be answered."
            );
        }


        // 5. Save the reply and update the status
        inquiry.setResponseMessage(responseMessage.trim());
        inquiry.setStatus(inquiryStatus.ANSWERED);

        return inquiryRepository.save(inquiry);
    }
    public List<Inquiry> getInquiriesByAgent(Long agentUserId) {
        if (agentUserId == null || agentUserId <= 0) {
            throw new IllegalArgumentException("Invalid agent user ID.");
        }

        return inquiryRepository.findByAgentUserId(agentUserId);
    }

    // Viewing request: four parameters method overloading applied
    public Inquiry createGeneralInquiry(
            Long buyerId,
            Long propertyId,
            String message,
            OffsetDateTime requestedViewingAt
    ) {
        if (buyerId == null || buyerId <= 0) {
            throw new IllegalArgumentException("Invalid buyer ID.");
        }

        if (propertyId == null || propertyId <= 0) {
            throw new IllegalArgumentException("Invalid property ID.");
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Message cannot be empty.");
        }

        if (requestedViewingAt == null) {
            throw new IllegalArgumentException(
                    "Please select a viewing date and time."
            );
        }

        if (!requestedViewingAt.isAfter(OffsetDateTime.now())) {
            throw new IllegalArgumentException(
                    "Viewing date and time must be in the future."
            );
        }

        if (!propertyLookupRepository.existsById(propertyId)) {
            throw new IllegalArgumentException("Property not found.");
        }

        Inquiry inquiry = new Inquiry(
                buyerId,
                propertyId,
                message.trim()
        );

        inquiry.setInquiryType(inquiryType.VIEWING);
        inquiry.setRequestedViewingAt(requestedViewingAt);
        inquiry.setStatus(inquiryStatus.PENDING);

        return inquiryRepository.save(inquiry);
    }
    public Inquiry respondToViewingRequest(
            Long inquiryId,
            Long agentUserId,
            boolean approved,
            String responseMessage
    ) {
        if (inquiryId == null || inquiryId <= 0) {
            throw new IllegalArgumentException("Invalid inquiry ID.");
        }

        if (agentUserId == null || agentUserId <= 0) {
            throw new IllegalArgumentException("Invalid agent user ID.");
        }

        Inquiry inquiry = inquiryRepository.findById(inquiryId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Inquiry not found.")
                );

        // Only the assigned agent can make the decision.
        if (!propertyLookupRepository.isAssignedAgent(
                inquiry.getPropertyId(), agentUserId)) {
            throw new IllegalArgumentException(
                    "You can only manage requests for your assigned properties."
            );
        }

        if (inquiry.getInquiryType() != inquiryType.VIEWING) {
            throw new IllegalArgumentException(
                    "This action is only available for viewing requests."
            );
        }

        if (inquiry.getStatus() != inquiryStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending viewing requests can be approved or rejected."
            );
        }

        // An agent cannot approve a viewing whose time has already passed.
        if (approved) {
            OffsetDateTime viewingTime = inquiry.getRequestedViewingAt();

            if (viewingTime == null
                    || !viewingTime.isAfter(OffsetDateTime.now())) {
                throw new IllegalArgumentException(
                        "Cannot approve a viewing without a future date and time."
                );
            }
        }

        inquiry.setStatus(
                approved
                        ? inquiryStatus.APPROVED
                        : inquiryStatus.REJECTED
        );

        // Save an optional agent message, or a default response.
        String reply = responseMessage == null
                ? ""
                : responseMessage.trim();

        if (reply.isEmpty()) {
            reply = approved
                    ? "Your viewing request has been approved."
                    : "Your viewing request has been rejected.";
        }

        inquiry.setResponseMessage(reply);

        return inquiryRepository.save(inquiry);
    }
    public Inquiry completeViewingRequest(
            Long inquiryId,
            Long agentUserId
    ) {
        if (inquiryId == null || inquiryId <= 0) {
            throw new IllegalArgumentException("Invalid inquiry ID.");
        }

        if (agentUserId == null || agentUserId <= 0) {
            throw new IllegalArgumentException("Invalid agent user ID.");
        }

        Inquiry inquiry = inquiryRepository.findById(inquiryId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Inquiry not found.")
                );

        if (!propertyLookupRepository.isAssignedAgent(
                inquiry.getPropertyId(), agentUserId)) {
            throw new IllegalArgumentException(
                    "You can only manage viewings for your assigned properties."
            );
        }

        if (inquiry.getInquiryType() != inquiryType.VIEWING) {
            throw new IllegalArgumentException(
                    "Only viewing requests can be marked as completed."
            );
        }

        if (inquiry.getStatus() != inquiryStatus.APPROVED) {
            throw new IllegalArgumentException(
                    "Only approved viewings can be marked as completed."
            );
        }

        OffsetDateTime viewingTime = inquiry.getRequestedViewingAt();

        if (viewingTime == null
                || !viewingTime.isBefore(OffsetDateTime.now())) {
            throw new IllegalArgumentException(
                    "You can mark the viewing as completed after its scheduled time."
            );
        }

        inquiry.setStatus(inquiryStatus.COMPLETED);

        return inquiryRepository.save(inquiry);
    }
    public void validateSelectedProperty(Long propertyId) {
        if (propertyId == null || propertyId <= 0) {
            throw new IllegalArgumentException(
                    "Please select a property before making an inquiry."
            );
        }

        if (!propertyLookupRepository.existsById(propertyId)) {
            throw new IllegalArgumentException(
                    "Property not found. Please select another property."
            );
        }
    }
}
