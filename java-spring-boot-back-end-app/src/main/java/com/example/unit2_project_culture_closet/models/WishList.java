package com.example.unit2_project_culture_closet.models;

import jakarta.persistence.*;

@Entity
@Table(name = "wishlists", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "donation_id"})
})
public class WishList {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // One user can have many wishlist entries.
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    //One donation can appear in many users' wishlists.
    @ManyToOne
    @JoinColumn(name = "donation_id")
    private Donation donation;

    public WishList() {}

    public WishList(User user,Donation donation) {
        this.user = user;
        this.donation = donation;
    }


    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public Donation getDonation() {
        return donation;
    }
    public  void setUser(User user) {
        this.user = user;
    }

    public  void setDonation(Donation donation) {
        this.donation = donation;
    }
}
