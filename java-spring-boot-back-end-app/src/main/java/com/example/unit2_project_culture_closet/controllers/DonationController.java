package com.example.unit2_project_culture_closet.controllers;

import com.example.unit2_project_culture_closet.dto.DonationResponse;
import com.example.unit2_project_culture_closet.models.Donation;
import com.example.unit2_project_culture_closet.models.DonationRequest;
import com.example.unit2_project_culture_closet.models.User;
import com.example.unit2_project_culture_closet.repositories.DonationRepository;
import com.example.unit2_project_culture_closet.repositories.DonationRequestRepository;
import com.example.unit2_project_culture_closet.repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/donations")
public class DonationController {

    private final DonationRepository donationRepository;
    private final UserRepository userRepository;
    private final DonationRequestRepository donationRequestRepository;

    public DonationController(DonationRepository donationRepository,
                              UserRepository userRepository,
                              DonationRequestRepository donationRequestRepository) {
        this.donationRepository = donationRepository;
        this.userRepository = userRepository;
        this.donationRequestRepository = donationRequestRepository;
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
        List<Donation> donations = donationRepository.findAll()
                .stream()
                .filter(donation -> !Boolean.TRUE.equals(donation.getArchived()))
                .toList();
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

    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public ResponseEntity<DonationResponse> updateDress(
            @PathVariable Long id,
            @RequestPart("donation") Donation updatedDonation,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) throws IOException {

        Donation existingDonation = donationRepository.findById(id).orElse(null);

        if (existingDonation == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        existingDonation.setItemName(updatedDonation.getItemName());
        existingDonation.setCultureTradition(updatedDonation.getCultureTradition());
        existingDonation.setGender(updatedDonation.getGender());
        existingDonation.setAge(updatedDonation.getAge());
        existingDonation.setSize(updatedDonation.getSize());
        existingDonation.setCondition(updatedDonation.getCondition());

        // Replace image only if a new image was uploaded
        if (image != null && !image.isEmpty()) {
            existingDonation.setImageUrl(saveImage(image));
        }

        Donation savedDonation = donationRepository.save(existingDonation);

        return new ResponseEntity<>(
                new DonationResponse(savedDonation),
                HttpStatus.OK
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteDressById(@PathVariable Long id) {

        Donation existingDonation = donationRepository.findById(id).orElse(null);

        if (existingDonation == null) {
            return new ResponseEntity<>("Donation not found", HttpStatus.NOT_FOUND);
        }

        // Cancel pending requests for this donation
        List<DonationRequest> requests =
                donationRequestRepository.findByDonation_Id(id);

        for (DonationRequest request : requests) {
            if ("PENDING".equalsIgnoreCase(request.getStatus())) {
                request.setStatus("DONATION_REMOVED");
                request.setUpdatedTime(LocalDateTime.now());
            }
        }

        donationRequestRepository.saveAll(requests);

        // Archive the donation
        existingDonation.setArchived(true);
        donationRepository.save(existingDonation);

        return new ResponseEntity<>("Donation archived successfully", HttpStatus.OK);
    }


}
