package com.example.unit2_project_culture_closet.controllers;

import com.example.unit2_project_culture_closet.dto.DonationResponse;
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
    public ResponseEntity<DonationResponse> getDressById(@PathVariable Long id) {

        Donation donation = donationRepository.findById(id).orElse(null);

        if (donation == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        DonationResponse response = new DonationResponse(donation);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public Donation updateDress(@PathVariable Long id,@RequestBody Donation updatedDonation){

        Donation existingDonation = donationRepository.findById(id).orElse(null);

        if (existingDonation == null) {
            return null;
        }

        existingDonation.setItemName(updatedDonation.getItemName());
        existingDonation.setCultureTradition(updatedDonation.getCultureTradition());
        existingDonation.setGender(updatedDonation.getGender());
        existingDonation.setAge(updatedDonation.getAge());
        existingDonation.setCondition(updatedDonation.getCondition());
        existingDonation.setImageUrl(updatedDonation.getImageUrl());
        existingDonation.setAvailable(updatedDonation.getAvailable());
        return donationRepository.save(existingDonation)  ;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteDressById(@PathVariable Long id){
        Donation existingDonation = donationRepository.findById(id).orElse(null);

        if (existingDonation == null) {
            return new ResponseEntity<>("Donation not found", HttpStatus.NOT_FOUND);
        }
         donationRepository.deleteById(id);
        return new ResponseEntity<>("Donation deleted successfully", HttpStatus.OK);
    }


}
