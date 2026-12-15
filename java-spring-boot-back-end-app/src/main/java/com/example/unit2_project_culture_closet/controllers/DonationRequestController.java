package com.example.unit2_project_culture_closet.controllers;

import com.example.unit2_project_culture_closet.dto.DonationRequestInput;
import com.example.unit2_project_culture_closet.dto.DonationRequestResponse;
import com.example.unit2_project_culture_closet.dto.StatusInput;
import com.example.unit2_project_culture_closet.models.Donation;
import com.example.unit2_project_culture_closet.models.DonationRequest;
import com.example.unit2_project_culture_closet.models.User;
import com.example.unit2_project_culture_closet.repositories.DonationRepository;
import com.example.unit2_project_culture_closet.repositories.DonationRequestRepository;
import com.example.unit2_project_culture_closet.repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/requests")
public class DonationRequestController {

    // Injects the repositories so we can access the database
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

@PostMapping
    public DonationRequestResponse sendRequest(@RequestBody DonationRequestInput input){

    // Extracting the donationId and requesterId from the input
    Long donationId = input.getDonationId();
    Long requesterId = input.getRequesterId();

    //Find the donation and requester
    Donation donation = donationRepository.findById(donationId)
            .orElse(null);

    User requester = userRepository.findById(requesterId)
            .orElse(null);

    //Check whether the records exist
    if (donation == null) {
        throw new RuntimeException("Donation not found");
    }

    if (requester == null) {
        throw new RuntimeException("Requester not found");
    }
    //Check whether the requester is the donor
    if (donation.getDonor().getId().equals(requester.getId())) {
        throw new RuntimeException("You cannot request your own donation");
    }

    //Check donation availability
    if (!Boolean.TRUE.equals(donation.getAvailable())) {
        throw new RuntimeException("This donation is not available");
    }

    //Create the DonationRequest entity
    DonationRequest newRequest = new DonationRequest();

    // Set the properties of the new request
    newRequest.setDonation(donation);
    newRequest.setRequester(requester);
    newRequest.setStatus("PENDING");
    newRequest.setRequestDate(LocalDateTime.now());
    newRequest.setUpdatedTime(LocalDateTime.now());
    newRequest.setRequesterNotes(input.getRequesterNotes());

    //Save the request
    DonationRequest savedRequest = donationRequestRepository.save(newRequest);

    //Mark the donation as unavailable
    donation.setAvailable(false);
    donationRepository.save(donation);

    //Create the response DTO
    return new DonationRequestResponse(
            savedRequest.getId(),
            donation.getId(),
            donation.getItemName(),
            donation.getImageUrl(),
            requester.getId(),
            requester.getFullName(),
            savedRequest.getStatus(),
            savedRequest.getRequestDate(),
            savedRequest.getUpdatedTime(),
            savedRequest.getPickupDate(),
            savedRequest.getRequesterNotes(),
            savedRequest.getPickupDetails()
    );

}

@PutMapping("/{id}/status")
    public ResponseEntity<DonationRequestResponse> updateRequestStatus(
            @PathVariable Long id,  @RequestBody StatusInput input){

        // Finding request by id
        DonationRequest request = donationRequestRepository.findById(id)
                .orElse(null);

        // checking the request exist
        if (request == null) {
            throw new RuntimeException("Request not found");
        }

        // Getting the donor of the donation associated with the request
        User donor = request.getDonation().getDonor();

        // Getting the userId and status from the input
        Long userId = input.getUserId();
        String status = input.getStatus();

        //logged-in user's ID matches the donor ID
        if (!donor.getId().equals(userId)) {
            throw new RuntimeException("You are not authorized to update this request");
        }

        if (!"PENDING".equals(request.getStatus())) {
            throw new RuntimeException("Only pending requests can be updated");
        }

        if(!"ACCEPTED".equals(status) && !"REJECTED".equals(status)) {
            throw new RuntimeException("Invalid status");
        }
        // Updating the status and donation availability
        if(status.equals("ACCEPTED")){
            request.setStatus("ACCEPTED");
            request.getDonation().setAvailable(false);
            request.setPickupDate(input.getPickupDate());
            request.setPickupDetails(input.getPickupDetails());

        }else {
            request.setStatus("REJECTED");
            request.getDonation().setAvailable(true);
        }

        request.setUpdatedTime(LocalDateTime.now());

        //Save the request
        DonationRequest savedRequest = donationRequestRepository.save(request);
        donationRepository.save(savedRequest.getDonation());

        // Create the response DTO
        DonationRequestResponse response = new DonationRequestResponse(
                savedRequest.getId(),
                savedRequest.getDonation().getId(),
                savedRequest.getDonation().getItemName(),
                savedRequest.getDonation().getImageUrl(),
                savedRequest.getRequester().getId(),
                savedRequest.getRequester().getFullName(),
                savedRequest.getStatus(),
                savedRequest.getRequestDate(),
                savedRequest.getUpdatedTime(),
                savedRequest.getPickupDate(),
                savedRequest.getRequesterNotes(),
                savedRequest.getPickupDetails()
        );
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @PutMapping("/{id}/complete")
    public ResponseEntity<DonationRequestResponse> completeRequest(
            @PathVariable Long id,
            @RequestParam Long requesterId) {

        // Find the request by ID
        DonationRequest request = donationRequestRepository.findById(id)
                .orElse(null);

        if (request == null) {
            throw new RuntimeException("Request not found");
        }

        // Verify that the logged-in user is the requester
        if (!request.getRequester().getId().equals(requesterId)) {
            throw new RuntimeException("You are not authorized to complete this request");
        }

        // Only accepted requests can be completed
        if (!"ACCEPTED".equals(request.getStatus())) {
            throw new RuntimeException("Only accepted requests can be completed");
        }

        // Update request status
        request.setStatus("COMPLETED");
        request.setUpdatedTime(LocalDateTime.now());

        // Save the updated request
        DonationRequest savedRequest = donationRequestRepository.save(request);

        // Create the response DTO
        DonationRequestResponse response = new DonationRequestResponse(
                savedRequest.getId(),
                savedRequest.getDonation().getId(),
                savedRequest.getDonation().getItemName(),
                savedRequest.getDonation().getImageUrl(),
                savedRequest.getRequester().getId(),
                savedRequest.getRequester().getFullName(),
                savedRequest.getStatus(),
                savedRequest.getRequestDate(),
                savedRequest.getUpdatedTime(),
                savedRequest.getPickupDate(),
                savedRequest.getRequesterNotes(),
                savedRequest.getPickupDetails()
        );
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<List<DonationRequestResponse>> getAllRequests() {

        // Get all donation requests from the database
        List<DonationRequest> requests = donationRequestRepository.findAll();

        // Convert each request into a response DTO
        List<DonationRequestResponse> response = requests.stream()
                .map(request -> new DonationRequestResponse(
                        request.getId(),
                        request.getDonation().getId(),
                        request.getDonation().getItemName(),
                        request.getDonation().getImageUrl(),
                        request.getRequester().getId(),
                        request.getRequester().getFullName(),
                        request.getStatus(),
                        request.getRequestDate(),
                        request.getUpdatedTime(),
                        request.getPickupDate(),
                        request.getRequesterNotes(),
                        request.getPickupDetails()
                ))
                .toList();

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DonationRequestResponse> getRequestById(
            @PathVariable Long id) {

        //Get the request by ID
        DonationRequest request = donationRequestRepository
                .findById(id)
                .orElse(null);

        if (request == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        DonationRequestResponse response = new DonationRequestResponse(
                request.getId(),
                request.getDonation().getId(),
                request.getDonation().getItemName(),
                request.getDonation().getImageUrl(),
                request.getRequester().getId(),
                request.getRequester().getFullName(),
                request.getStatus(),
                request.getRequestDate(),
                request.getUpdatedTime(),
                request.getPickupDate(),
                request.getRequesterNotes(),
                request.getPickupDetails()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/requester/{requesterId}")
    public ResponseEntity<List<DonationRequestResponse>> getRequestsByRequester(
            @PathVariable Long requesterId) {

        // Find requests made by this requester
        List<DonationRequest> requests =
                donationRequestRepository.findByRequester_IdAndHiddenByRequesterFalse(requesterId);

        // Convert entities into response DTOs
        List<DonationRequestResponse> response = requests.stream()
                .map(request -> new DonationRequestResponse(
                        request.getId(),
                        request.getDonation().getId(),
                        request.getDonation().getItemName(),
                        request.getDonation().getImageUrl(),
                        request.getRequester().getId(),
                        request.getRequester().getFullName(),
                        request.getStatus(),
                        request.getRequestDate(),
                        request.getUpdatedTime(),
                        request.getPickupDate(),
                        request.getRequesterNotes(),
                        request.getPickupDetails()
                ))
                .toList();

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/donor/{donorId}")
    public ResponseEntity<List<DonationRequestResponse>> getRequestsByDonor(
            @PathVariable Long donorId) {

        // Get all donation requests
        List<DonationRequest> requests = donationRequestRepository.findAll();

        // Filter requests belonging to this donor
        List<DonationRequest> donorRequests = requests.stream()
                .filter(request ->
                        request.getDonation().getDonor().getId().equals(donorId))
                .toList();

        // Convert requests into response DTOs
        List<DonationRequestResponse> response = donorRequests.stream()
                .map(request -> new DonationRequestResponse(
                        request.getId(),
                        request.getDonation().getId(),
                        request.getDonation().getItemName(),
                        request.getDonation().getImageUrl(),
                        request.getRequester().getId(),
                        request.getRequester().getFullName(),
                        request.getStatus(),
                        request.getRequestDate(),
                        request.getUpdatedTime(),
                        request.getPickupDate(),
                        request.getRequesterNotes(),
                        request.getPickupDetails()
                ))
                .toList();

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping("/{id}/hide")
    public ResponseEntity<String> hideCompletedRequest(
            @PathVariable Long id,
            @RequestParam Long requesterId) {

       // Find the request by ID
        DonationRequest request = donationRequestRepository.findById(id)
                .orElse(null);

        if (request == null) {
            return ResponseEntity.notFound().build();
        }

        // Make sure this request belongs to the requester
        if (!request.getRequester().getId().equals(requesterId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You cannot remove another user's request.");
        }

        // Only completed requests can be hidden
        if (!"COMPLETED".equalsIgnoreCase(request.getStatus())) {
            return ResponseEntity.badRequest()
                    .body("Only completed requests can be removed.");
        }

        // Mark the request as hidden
        request.setHiddenByRequester(true);

        // Save the updated request
        donationRequestRepository.save(request);

        return ResponseEntity.ok("Request removed from My Requests.");
    }

// Allow a requester to delete only their own rejected request
@DeleteMapping("/{id}")
public ResponseEntity<String> deleteRejectedRequest( @PathVariable Long id,
        @RequestParam Long requesterId) {

    // Find the request by ID
    DonationRequest request = donationRequestRepository
            .findById(id)
            .orElse(null);

    if (request == null) {
        return new ResponseEntity<>("Request not found", HttpStatus.NOT_FOUND);
    }

    // Check that the logged-in requester owns this request
    if (!request.getRequester().getId().equals(requesterId)) {
        return new ResponseEntity<>("Not authorized", HttpStatus.FORBIDDEN);
    }

    // Only rejected requests can be deleted
    if (!"REJECTED".equals(request.getStatus()) &&
            !"DONATION_REMOVED".equals(request.getStatus()) ) {
        return new ResponseEntity<>(
                "only rejected or donation-removed requests can be deleted",
                HttpStatus.BAD_REQUEST
        );
    }

    // Delete the request
    donationRequestRepository.delete(request);

    // Return a success response
    return new ResponseEntity<>("Request deleted successfully", HttpStatus.OK);

  }

}