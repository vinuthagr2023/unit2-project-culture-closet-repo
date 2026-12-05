package com.example.unit2_project_culture_closet.dto;

import java.time.LocalDate;

public class StatusInput {
    private Long userId;
    private String status;
    private String pickupDetails;
    private LocalDate pickupDate;

    public StatusInput() {
    }

    public LocalDate getPickupDate() {
        return pickupDate;
    }

    public void setPickupDate(LocalDate pickupDate) {
        this.pickupDate = pickupDate;
    }

    public String getPickupDetails() {
        return pickupDetails;
    }

    public void setPickupDetails(String pickupDetails) {
        this.pickupDetails = pickupDetails;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
