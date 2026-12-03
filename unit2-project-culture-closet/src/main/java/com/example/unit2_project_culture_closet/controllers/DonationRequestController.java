package com.example.unit2_project_culture_closet.controllers;

import com.example.unit2_project_culture_closet.repositories.DonationRequestRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/requests")
public class DonationRequestController {

    private final DonationRequestRepository donationRequestRepository;

    public DonationRequestController(DonationRequestRepository donationRequestRepository){
        this.donationRequestRepository = donationRequestRepository;
    }

    @PostMapping

}
