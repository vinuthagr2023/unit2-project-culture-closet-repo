package com.example.unit2_project_culture_closet.dto;

import com.example.unit2_project_culture_closet.models.Donation;

public class DonationResponse {
    private Long id;
    private String itemName;
    private String cultureTradition;
    private String gender;
    private String age;
    private String condition;
    private String size;
    private String imageUrl;
    private Boolean available;
    private Boolean archived;
    private UserResponse donor;

    public DonationResponse(Donation donation) {
        this.id = donation.getId();
        this.itemName = donation.getItemName();
        this.cultureTradition = donation.getCultureTradition();
        this.gender = donation.getGender();
        this.age = donation.getAge();
        this.condition = donation.getCondition();
        this.size = donation.getSize();
        this.imageUrl = donation.getImageUrl();
        this.available = donation.getAvailable();
        this.archived = donation.getArchived();

        if (donation.getDonor() != null) {
            this.donor = new UserResponse(
                    donation.getDonor().getId(),
                    donation.getDonor().getFullName(),
                    donation.getDonor().getEmail(),
                    donation.getDonor().getPhoneNo()
            );
        }
    }

    public Boolean getArchived() {
        return archived;
    }

    public Long getId() {
        return id;
    }

    public String getItemName() {
        return itemName;
    }

    public String getCultureTradition() {
        return cultureTradition;
    }

    public String getGender() {
        return gender;
    }

    public String getSize() {
        return size;
    }

    public String getAge() {
        return age;
    }

    public String getCondition() {
        return condition;
    }

    public Boolean getAvailable() {
        return available;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public UserResponse getDonor() {
        return donor;
    }
}
