package com.example.unit2_project_culture_closet.controllers;

import com.example.unit2_project_culture_closet.dto.WishListResponse;
import com.example.unit2_project_culture_closet.models.Donation;
import com.example.unit2_project_culture_closet.models.User;
import com.example.unit2_project_culture_closet.models.WishList;
import com.example.unit2_project_culture_closet.repositories.DonationRepository;
import com.example.unit2_project_culture_closet.repositories.UserRepository;
import com.example.unit2_project_culture_closet.repositories.WishListRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/wishlists")
public class WishListController {

    // Injects the repositories so we can access the database
    @Autowired
    private WishListRepository wishListRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DonationRepository donationRepository;

    @PostMapping
    public ResponseEntity<?> addToWishList(@RequestParam  Long userId,
                                          @RequestParam Long donationId) {
        // Check if the user exists
        if (!userRepository.existsById(userId)) {
            return ResponseEntity.badRequest().body("User not found");
        }

        // Check if the donation exists
        if (!donationRepository.existsById(donationId)) {
            return ResponseEntity.badRequest().body("Donation not found");
        }

        // Check for duplicate wishlist entry
        if (wishListRepository.findByUser_IdAndDonation_Id(userId, donationId).isPresent()) {
            return ResponseEntity.badRequest().body("This item is already in your wishlist");
        }

        // Create and save the new wishlist entry
        User user = userRepository.findById(userId).orElse(null);
        Donation donation = donationRepository.findById(donationId).orElse(null);

        // Prevent users from adding their own donations
        if (donation.getDonor() != null) {
            if (donation.getDonor().getId().equals(userId)) {
                return ResponseEntity.badRequest()
                        .body("You cannot add your own donation to wishlist");
            }
        }

        // Prevent unavailable donations
        if (!donation.getAvailable()) {
            return ResponseEntity.badRequest()
                    .body("This donation is no longer available");
        }

        // Create and save the new wishlist entry
        WishList wishListEntry = new WishList(user, donation);
        wishListRepository.save(wishListEntry);

        // Return a success response
        return ResponseEntity.ok("Item added to wishlist");
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getWishListByUserId(@PathVariable Long userId) {

        // Check if the user exists
        if (!userRepository.existsById(userId)) {
            return ResponseEntity.badRequest().body("User not found");
        }

        // Retrieve wishlist entries for this
        List<WishList> wishListEntries = wishListRepository.findByUser_Id(userId);

        // Map the wishlist entries to response DTOs
        List<WishListResponse> response= wishListEntries.stream()
                .map(entry -> new WishListResponse(entry.getId(), entry.getDonation()))
                .toList();

        // Return the wishlist entries
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> removeFromWishList(@PathVariable Long id) {

        // Check if the wishlist entry exists
        if (!wishListRepository.existsById(id)) {
            return ResponseEntity.badRequest().body("Wishlist entry not found");
        }

        // Delete the wishlist entry
        wishListRepository.deleteById(id);

        // Return a success response
        return ResponseEntity.ok("Item removed from wishlist");
    }
}
