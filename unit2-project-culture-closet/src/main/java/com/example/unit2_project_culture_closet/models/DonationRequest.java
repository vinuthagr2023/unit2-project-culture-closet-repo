package com.example.unit2_project_culture_closet.models;

import jakarta.persistence.*;

@Entity
@Table(name = "donation_request")
public class DonationRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;




}
