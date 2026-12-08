package com.example.unit2_project_culture_closet.controllers;

import com.example.unit2_project_culture_closet.dto.DonationResponse;
import com.example.unit2_project_culture_closet.models.Donation;
import com.example.unit2_project_culture_closet.models.User;
import com.example.unit2_project_culture_closet.repositories.DonationRepository;
import com.example.unit2_project_culture_closet.repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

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


    private String saveImage(MultipartFile image) throws IOException {
        if (image == null || image.isEmpty()) {
            return null;
        }

        String originalFilename = image.getOriginalFilename();
        String extension = "";

        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(
                    originalFilename.lastIndexOf(".")
            );
        }

        String filename = UUID.randomUUID() + extension;

        Path uploadDirectory = Path.of("uploads").toAbsolutePath();
        Files.createDirectories(uploadDirectory);

        Path filePath = uploadDirectory.resolve(filename);
        image.transferTo(filePath);

        return "http://localhost:8080/uploads/" + filename;
    }


    @PostMapping(consumes = "multipart/form-data")
    public DonationResponse addDonation(
            @RequestPart("donation") Donation donation,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) throws IOException {

        if (donation.getDonor() == null || donation.getDonor().getId() == null) {
            throw new RuntimeException("Donor information is required");
        }

        User donor = userRepository.findById(donation.getDonor().getId())
                .orElseThrow(() -> new RuntimeException("Donor not found"));

        donation.setDonor(donor);

        if (image != null && !image.isEmpty()) {
            donation.setImageUrl(saveImage(image));
        }

        Donation savedDonation = donationRepository.save(donation);

        return new DonationResponse(savedDonation);
    }



    @GetMapping
    public ResponseEntity<List<DonationResponse>> getAllDresses() {
        List<Donation> donations = donationRepository.findAll();
        List<DonationResponse> response = donations.stream()
                .map(DonationResponse::new).toList();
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
    public ResponseEntity<String> deleteDressById(@PathVariable Long id) {

        Donation existingDonation = donationRepository.findById(id).orElse(null);

        if (existingDonation == null) {
            return new ResponseEntity<>("Donation not found", HttpStatus.NOT_FOUND);
        }

        // Delete the associated image file
        String imageUrl = existingDonation.getImageUrl();

        if (imageUrl != null && !imageUrl.isBlank()) {
            try {
                String filename = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);

                Path imagePath = Path.of("uploads").toAbsolutePath().resolve(filename);

                Files.deleteIfExists(imagePath);

            } catch (IOException e) {
                return new ResponseEntity<>(
                        "Unable to delete donation image",
                        HttpStatus.INTERNAL_SERVER_ERROR
                );
            }
        }

        // Delete donation from MySQL
        donationRepository.delete(existingDonation);

        return new ResponseEntity<>("Donation deleted successfully", HttpStatus.OK);
    }


}
