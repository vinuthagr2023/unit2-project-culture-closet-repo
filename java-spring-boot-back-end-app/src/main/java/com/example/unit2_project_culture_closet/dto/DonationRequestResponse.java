package com.example.unit2_project_culture_closet.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class DonationRequestResponse {
    private Long id;
    private Long donationId;
    private String itemName;
    private String imageUrl;
    private Long requesterId;
    private String requesterName;
    private String status;
    private LocalDateTime requestDate;
    private LocalDateTime updatedTime;
    private LocalDate pickupDate;
    private String requesterNotes;
    private String pickupDetails;

    public DonationRequestResponse(Long id, Long donationId, String itemName,
                                   String imageUrl, Long requesterId, String requesterName,
                                   String status, LocalDateTime requestDate,
                                   LocalDateTime updatedTime, LocalDate pickupDate,
                                   String requesterNotes, String pickupDetails) {
        this.id = id;
        this.donationId = donationId;
        this.itemName = itemName;
        this.imageUrl = imageUrl;
        this.requesterId = requesterId;
        this.requesterName = requesterName;
        this.status = status;
        this.requestDate = requestDate;
        this.updatedTime = updatedTime;
        this.pickupDate = pickupDate;
        this.requesterNotes = requesterNotes;
        this.pickupDetails = pickupDetails;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public Long getId() {
        return id;
    }

    public String getPickupDetails() {
        return pickupDetails;
    }

    public String getRequesterNotes() {
        return requesterNotes;
    }

     public Long getDonationId() {
        return donationId;
    }

    public String getItemName() {
        return itemName;
    }

    public Long getRequesterId() {
        return requesterId;
    }

    public String getRequesterName() {
        return requesterName;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getRequestDate() {
        return requestDate;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public LocalDate getPickupDate() {
        return pickupDate;
    }


}
