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

    // Repositories for accessing the database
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

    // Helper method to save the uploaded image and return its URL
    private String saveImage(MultipartFile image) throws IOException {

        if (image == null || image.isEmpty()) {
            return null;
        }

        // Get the original filename and extract its extension.
        String originalFilename = image.getOriginalFilename();
        String extension = "";

        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(
                    originalFilename.lastIndexOf(".")
            );
        }

        // Generate a unique filename using UUID to avoid duplicate image names.
        String filename = UUID.randomUUID() + extension;

        // Create the uploads directory if it doesn't exist .
        Path uploadDirectory = Path.of("uploads").toAbsolutePath();
        Files.createDirectories(uploadDirectory);

        //Save the image to the uploads directory
        Path filePath = uploadDirectory.resolve(filename);
        image.transferTo(filePath);

        // Return the URL to access the uploaded image (Donation record).
        return "http://localhost:8080/uploads/" + filename;
    }

    @PostMapping(consumes = "multipart/form-data")
    public DonationResponse addDonation(
            @RequestPart("donation") Donation donation,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) throws IOException {

        // Validate that donor information and donor ID are provided.
        if (donation.getDonor() == null || donation.getDonor().getId() == null) {
            throw new RuntimeException("Donor information is required");
        }

        //validate that the donor exists in the database.
        User donor = userRepository.findById(donation.getDonor().getId())
                .orElseThrow(() -> new RuntimeException("Donor not found"));

        // Set the donor for the donation
        donation.setDonor(donor);

        // If an image is provided, save it and set the image URL for the donation.
        if (image != null && !image.isEmpty()) {
            donation.setImageUrl(saveImage(image));
        }

        // Save the donation to the database and return a response with the saved donation details.
        Donation savedDonation = donationRepository.save(donation);

        return new DonationResponse(savedDonation);
    }

    @GetMapping
    public ResponseEntity<List<DonationResponse>> getAllDresses() {

        // Retrieve all donations that are not archived .
        List<Donation> donations = donationRepository.findAll()
                .stream()
                .filter(donation -> !Boolean.TRUE.equals(donation.getArchived()))
                .toList();

        // Convert donation entities into DonationResponse objects.
        List<DonationResponse> response = donations.stream()
                .map(DonationResponse::new).toList();

        // Return the list of DonationResponse objects with an HTTP 200 OK status.
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DonationResponse> getDressById(@PathVariable Long id) {

        // Retrieve the donation by its ID from the database.
        Donation donation = donationRepository.findById(id).orElse(null);

        if (donation == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        // Create a DonationResponse object to return the donation details.
        DonationResponse response = new DonationResponse(donation);

        // Return the DonationResponse object with an HTTP 200 OK status.
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public ResponseEntity<DonationResponse> updateDress(
            @PathVariable Long id,
            @RequestPart("donation") Donation updatedDonation,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) throws IOException {

        // Retrieve the existing donation from the database by its ID.
        Donation existingDonation = donationRepository.findById(id).orElse(null);

        if (existingDonation == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        // Update the existing donation's fields with the new values from the updated donation.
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

        // Save the updated donation to the database and return a response.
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

        // Cancel all pending requests for this donation
        List<DonationRequest> requests =
                donationRequestRepository.findByDonation_Id(id);

        for (DonationRequest request : requests) {
            if ("PENDING".equalsIgnoreCase(request.getStatus())) {
                // Update the status of the request to "DONATION_REMOVED" and set the updated time.
                request.setStatus("DONATION_REMOVED");
                request.setUpdatedTime(LocalDateTime.now());
            }
        }

        // Save the updated requests to the database
        donationRequestRepository.saveAll(requests);

        // Archive the donation instead of permanently deleting it.
        existingDonation.setArchived(true);
        donationRepository.save(existingDonation);

        //Return Success message
        return new ResponseEntity<>("Donation archived successfully", HttpStatus.OK);
    }


}
