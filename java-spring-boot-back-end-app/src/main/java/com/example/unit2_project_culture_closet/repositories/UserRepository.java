package com.example.unit2_project_culture_closet.repositories;

import com.example.unit2_project_culture_closet.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
   // use it for both registration (checking duplicate emails) and login (finding the user)
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

}
