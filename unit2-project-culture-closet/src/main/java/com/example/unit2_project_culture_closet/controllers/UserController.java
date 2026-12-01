package com.example.unit2_project_culture_closet.controllers;


import com.example.unit2_project_culture_closet.models.User;
import com.example.unit2_project_culture_closet.repositories.UserRepository;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository){
        this.userRepository = userRepository;
    }
    @PostMapping
    public User addNewUser(@RequestBody User user){
        return userRepository.save(user) ;
    }




}
