package com.example.unit2_project_culture_closet.controllers;

import com.example.unit2_project_culture_closet.models.Donation;
import com.example.unit2_project_culture_closet.repositories.DonationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donations")
public class DonationController {

    private final DonationRepository donationRepository;

    public DonationController(DonationRepository donationRepository) {
        this.donationRepository = donationRepository;
    }

    @PostMapping
    public Donation addDress(@RequestBody Donation donation){
        return donationRepository.save(donation);
    }


    @GetMapping
    public ResponseEntity<List<Donation>> getAllDresses() {
        List<Donation> donations = donationRepository.findAll();
        return new ResponseEntity<>(donations, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity getDressById(@PathVariable Long id){
        Donation donation = donationRepository.findById(id).orElse(null);
        return new ResponseEntity(donation,HttpStatus.OK);
    }


}
