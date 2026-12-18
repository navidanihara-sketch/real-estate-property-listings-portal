package com.example.real_estate_property_listings_portal.property.model;

import java.math.BigDecimal;

public class PropertyForm {

    private String title;
    private String description;
    private String propertyType;
    private String listingType;
    private String location;
    private BigDecimal price;
    private Integer bedrooms;
    private Integer bathrooms;
    private BigDecimal areaSqft;
    private String imagePath;

    public static PropertyForm fromProperty(Property property) {
        PropertyForm form = new PropertyForm();
        form.setTitle(property.getTitle());
        form.setDescription(property.getDescription());
        form.setPropertyType(property.getPropertyType());
        form.setListingType(property.getListingType());
        form.setLocation(property.getLocation());
        form.setPrice(property.getPrice());
        form.setBedrooms(property.getBedrooms());
        form.setBathrooms(property.getBathrooms());
        form.setAreaSqft(property.getAreaSqft());
        form.setImagePath(property.getImagePath());

        return form;
    }


    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPropertyType() {
        return propertyType;
    }

    public void setPropertyType(String propertyType) {
        this.propertyType = propertyType;
    }

    public String getListingType() {
        return listingType;
    }

    public void setListingType(String listingType) {
        this.listingType = listingType;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getBedrooms() {
        return bedrooms;
    }

    public void setBedrooms(Integer bedrooms) {
        this.bedrooms = bedrooms;
    }

    public Integer getBathrooms() {
        return bathrooms;
    }

    public void setBathrooms(Integer bathrooms) {
        this.bathrooms = bathrooms;
    }

    public BigDecimal getAreaSqft() {
        return areaSqft;
    }

    public void setAreaSqft(BigDecimal areaSqft) {
        this.areaSqft = areaSqft;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}