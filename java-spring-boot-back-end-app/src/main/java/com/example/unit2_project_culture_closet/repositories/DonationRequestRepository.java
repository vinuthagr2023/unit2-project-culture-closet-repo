package com.example.unit2_project_culture_closet.repositories;

import com.example.unit2_project_culture_closet.models.DonationRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface DonationRequestRepository extends JpaRepository<DonationRequest,Long> {
    // Finds all donation requests associated with a specific donation ID.
    List<DonationRequest> findByDonation_Id(Long donationId);

    // Finds all donation requests made by a specific requester (user).
    // Only returns requests where hiddenByRequester is false.
    // This excludes requests that the requester has hidden.
    List<DonationRequest> findByRequester_IdAndHiddenByRequesterFalse(Long requesterId);
}
