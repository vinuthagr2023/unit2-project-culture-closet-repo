package com.example.unit2_project_culture_closet.controllers;

import com.example.unit2_project_culture_closet.dto.DonationResponse;
import com.example.unit2_project_culture_closet.models.Donation;
import com.example.unit2_project_culture_closet.models.User;
import com.example.unit2_project_culture_closet.repositories.DonationRepository;
import com.example.unit2_project_culture_closet.repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donations")
public class DonationController {

    private final DonationRepository donationRepository;
    private final UserRepository userRepository;

    public DonationController(DonationRepository donationRepository,
                              UserRepository userRepository) {
        this.donationRepository = donationRepository;
        this.userRepository = userRepository;
    }

    @PostMapping
    public DonationResponse addDress(@RequestBody Donation donation){

        if(donation.getDonor()== null){
            throw new RuntimeException("Donor information is required");

        }
        Long donorId = donation.getDonor().getId();

        User donor = userRepository.findById(donorId).orElse(null);

        if (donor == null) {
            throw new RuntimeException("Donor ID does not exist");
        }

        donation.setDonor(donor);
        Donation savedDonation = donationRepository.save(donation);

        // Return only safe donation fields
        return new DonationResponse(savedDonation);

    }


    @GetMapping
    public ResponseEntity<List<DonationResponse>> getAllDresses() {
        List<Donation> donations = donationRepository.findAll();
        List<DonationResponse> response = donations.stream()
                .map(DonationResponse::new)
                .toList();
        return new ResponseEntity<>(response, HttpStatus.OK);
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
    public ResponseEntity<DonationResponse> updateDress(
            @PathVariable Long id,
            @RequestBody Donation updatedDonation) {

        Donation existingDonation = donationRepository.findById(id).orElse(null);

        if (existingDonation == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        existingDonation.setItemName(updatedDonation.getItemName());
        existingDonation.setCultureTradition(updatedDonation.getCultureTradition());
        existingDonation.setGender(updatedDonation.getGender());
        existingDonation.setAge(updatedDonation.getAge());
        existingDonation.setCondition(updatedDonation.getCondition());
        existingDonation.setImageUrl(updatedDonation.getImageUrl());
        existingDonation.setAvailable(updatedDonation.getAvailable());

        Donation savedDonation = donationRepository.save(existingDonation);

        DonationResponse response = new DonationResponse(savedDonation);

        return new ResponseEntity<>(response, HttpStatus.OK);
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
