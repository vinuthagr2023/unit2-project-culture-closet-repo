package com.example.unit2_project_culture_closet.controllers;


import com.example.unit2_project_culture_closet.dto.LoginInput;
import com.example.unit2_project_culture_closet.dto.UserResponse;
import com.example.unit2_project_culture_closet.models.User;
import com.example.unit2_project_culture_closet.repositories.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {
    // Injects the UserRepository and PasswordEncoder so we can access the database and handle password hashing
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder ){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping
    public UserResponse addNewUser(@RequestBody User user){

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already registered!");
        }

        // Hash the password before saving
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // saves the user, including the Bcrypt-hashed password, in MySQL
        User savedUser = userRepository.save(user);

        // Return only safe user information
        return new UserResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getPhoneNo()
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginInput input) {

        // Find user by email
        User user = userRepository.findByEmail(input.getEmail())
                .orElse(null);

        // Check whether user exists
        if (user == null) {
            return ResponseEntity.status(401)
                    .body("Invalid email or password");
        }

        // Compare entered password with stored Bcrypt password
        if (!passwordEncoder.matches(
                input.getPassword(),
                user.getPassword())) {

            return ResponseEntity.status(401)
                    .body("Invalid email or password");
        }

        // Return user details without password
        return ResponseEntity.ok(
                new UserResponse(
                        user.getId(),
                        user.getFullName(),
                        user.getEmail(),
                        user.getPhoneNo()
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserProfile(@PathVariable Long id){

        // Find the user in the database using the provided ID.
        // Returns null if the user does not exist.
        User user = userRepository.findById(id).orElse(null);

        // Check whether the user exists.
        if (user == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }


        // Create a response containing only safe user information.
        UserResponse response = new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNo()
        );

        //Return the user information with HTTP 200 (OK).
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateProfile(@PathVariable Long id,
                                                      @RequestBody User updatedUser){

        // Find the existing user in the database using the provided ID.
        // Returns null if the user does not exist.
        User existingUser = userRepository.findById(id).orElse(null);

        // If the user is not found, return HTTP 404 (Not Found)
        if(existingUser==null){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        // Update the existing user's email, full name, and phone number.
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setFullName(updatedUser.getFullName());
        existingUser.setPhoneNo(updatedUser.getPhoneNo());

        // Save the updated user information in the database.
        User savedUser = userRepository.save(existingUser);

        // Create a response containing only safe user information.
        UserResponse response = new UserResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getPhoneNo()
        );

        // Return the updated user information with HTTP 200 (OK).
        return new ResponseEntity<>(response,HttpStatus.OK);
    }

}
