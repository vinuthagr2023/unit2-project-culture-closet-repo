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

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder ){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping
    public UserResponse addNewUser(@RequestBody User user){

        System.out.println("Registration request received: " + user.getEmail());
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already registered!");
        }
        // Hash the password before saving
        user.setPassword(passwordEncoder.encode(user.getPassword()));
    // saves the user, including the BCrypt-hashed password, in MySQL
        User savedUser = userRepository.save(user);

        System.out.println("User saved successfully! ID: " + savedUser.getId());
    // Return only safe fields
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

        // Compare entered password with stored BCrypt password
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
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        UserResponse response = new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNo()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateProfile(@PathVariable Long id,
                                                      @RequestBody User updatedUser){
        User existingUser = userRepository.findById(id).orElse(null);
        if(existingUser==null){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setFullName(updatedUser.getFullName());
        existingUser.setPhoneNo(updatedUser.getPhoneNo());

        User savedUser = userRepository.save(existingUser);

        UserResponse response = new UserResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getPhoneNo()
        );
        return new ResponseEntity<>(response,HttpStatus.OK);
    }

}
