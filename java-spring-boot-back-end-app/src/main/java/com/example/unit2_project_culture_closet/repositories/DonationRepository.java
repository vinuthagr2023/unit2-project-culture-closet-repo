package com.example.unit2_project_culture_closet.repositories;

import com.example.unit2_project_culture_closet.models.Donation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DonationRepository extends JpaRepository<Donation,Long> {
}
