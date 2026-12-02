package com.example.unit2_project_culture_closet.models;

import jakarta.persistence.*;

@Entity
@Table(name = "clothing_donations")
public class ClothingDonation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String itemName;
    private String cultureTradition;
    private String gender;
    private String age;
    private String condition;
    private String imageUrl;
    private Boolean available = true;



}
