package com.example.unit2_project_culture_closet.dto;

import com.example.unit2_project_culture_closet.models.Donation;
import com.example.unit2_project_culture_closet.models.User;

public class WishListResponse {
    private Long id;
    DonationResponse donation;

    public WishListResponse(Long id, Donation donation) {
        this.id = id;
        this.donation = new DonationResponse(donation);
    }

    public Long getId() {
        return id;
    }

    public DonationResponse getDonation() {
        return donation;
    }
}
