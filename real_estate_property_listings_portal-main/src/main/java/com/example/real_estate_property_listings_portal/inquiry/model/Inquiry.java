package com.example.real_estate_property_listings_portal.inquiry.model;

import com.example.real_estate_property_listings_portal.common.enums.inquiryStatus;
import com.example.real_estate_property_listings_portal.common.enums.inquiryType;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "inquiries") // database table

public class Inquiry{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inquiry_id")
    private Long inquiryId;

    @Column(name = "buyer_id", nullable = false)
    private Long buyerId;

    @Column(name = "property_id", nullable = false)
    private Long propertyId;

    @Enumerated(EnumType.STRING)
    @Column(name = "inquiry_type", nullable = false, length = 10)
    private inquiryType inquiryType;

    @Column(name = "message", nullable = false, columnDefinition = "text")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private inquiryStatus status = inquiryStatus.PENDING;

    @Column(name = "requested_viewing_at")
    private OffsetDateTime requestedViewingAt;

    @Column(name = "response_message", columnDefinition = "text")
    private String responseMessage;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public Inquiry(){

    }

    public Inquiry(Long buyerId, Long propertyId, String message) {
        this.buyerId = buyerId;
        this.propertyId = propertyId;
        this.message = message;
    }

    @PrePersist
    protected void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }

    public Long getInquiryId() {
        return inquiryId;
    }

    public Long getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(Long buyerId) {
        this.buyerId = buyerId;
    }

    public Long getPropertyId() {
        return propertyId;
    }

    public void setPropertyId(Long propertyId) {
        this.propertyId = propertyId;
    }

    public inquiryType getInquiryType() {
        return inquiryType;
    }

    public void setInquiryType(inquiryType inquiryType) {
        this.inquiryType = inquiryType;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public inquiryStatus getStatus() {
        return status;
    }

    public void setStatus(inquiryStatus status) {
        this.status = status;
    }

    public OffsetDateTime getRequestedViewingAt() {
        return requestedViewingAt;
    }

    public void setRequestedViewingAt(
            OffsetDateTime requestedViewingAt) {
        this.requestedViewingAt = requestedViewingAt;
    }

    public String getResponseMessage() {
        return responseMessage;
    }

    public void setResponseMessage(String responseMessage) {
        this.responseMessage = responseMessage;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}