package com.example.unit2_project_culture_closet.repositories;

import com.example.unit2_project_culture_closet.models.WishList;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WishListRepository extends JpaRepository <WishList, Long> {
    // Retrieves all wishlist entries belonging to a specific user.
    List<WishList> findByUser_Id(Long userId);

    // Finds a wishlist entry for a specific user and donation. POST
    // Returns Optional because the entry may or may not exist. GET
    // Used to check for duplicate dresses before adding to wishlist.DELETE
    Optional<WishList> findByUser_IdAndDonation_Id(Long userId, Long donationId);
}
