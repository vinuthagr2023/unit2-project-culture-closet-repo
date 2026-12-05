package com.example.unit2_project_culture_closet.repositories;

import com.example.unit2_project_culture_closet.models.DonationRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DonationRequestRepository extends JpaRepository<DonationRequest,Long> {
}
