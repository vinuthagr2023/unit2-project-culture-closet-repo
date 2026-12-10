package com.example.unit2_project_culture_closet.repositories;

import com.example.unit2_project_culture_closet.models.DonationRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface DonationRequestRepository extends JpaRepository<DonationRequest,Long> {
    List<DonationRequest> findByDonation_Id(Long donationId);
    List<DonationRequest> findByRequester_IdAndHiddenByRequesterFalse(Long requesterId);
}
