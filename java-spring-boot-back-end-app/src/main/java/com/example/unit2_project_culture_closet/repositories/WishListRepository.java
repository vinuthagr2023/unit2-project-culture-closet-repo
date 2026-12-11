package com.example.unit2_project_culture_closet.repositories;

import com.example.unit2_project_culture_closet.models.WishList;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WishListRepository extends JpaRepository <WishList, Long> {
}
