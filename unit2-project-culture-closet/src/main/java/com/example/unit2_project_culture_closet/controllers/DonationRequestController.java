package com.example.unit2_project_culture_closet.controllers;

import com.example.unit2_project_culture_closet.dto.DonationRequestResponse;
import com.example.unit2_project_culture_closet.repositories.DonationRepository;
import com.example.unit2_project_culture_closet.repositories.DonationRequestRepository;
import com.example.unit2_project_culture_closet.repositories.UserRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/requests")
public class DonationRequestController {

    private final DonationRequestRepository donationRequestRepository;
    private final DonationRepository donationRepository;
    private final UserRepository userRepository;

    public DonationRequestController(
            DonationRequestRepository donationRequestRepository,
            DonationRepository donationRepository,
            UserRepository userRepository) {

        this.donationRequestRepository = donationRequestRepository;
        this.donationRepository = donationRepository;
        this.userRepository = userRepository;
    }



}
