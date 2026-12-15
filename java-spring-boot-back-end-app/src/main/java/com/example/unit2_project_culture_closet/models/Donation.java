package com.example.unit2_project_culture_closet.models;

import jakarta.persistence.*;

@Entity
@Table(name = "donations")
public class Donation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String itemName;
    private String cultureTradition;
    private String gender;
    private String age;
    @Column(name = "clothing_condition")
    private String condition;
    private String size;
    private String imageUrl;
    private Boolean available = true;
    private Boolean archived = false;

    @ManyToOne
    @JoinColumn(name = "donor_id")
    private User donor;

    public Donation(String itemName, String cultureTradition,
                    String gender, String age, String condition, String size,
                    String imageUrl, User donor, Boolean available, Boolean archived) {
        this.itemName = itemName;
        this.cultureTradition = cultureTradition;
        this.gender = gender;
        this.age = age;
        this.condition = condition;
        this.size = size;
        this.imageUrl = imageUrl;
        this.donor = donor;
        this.available = available;
        this.archived = archived;
    }

    public Donation() {
    }

    public Boolean getArchived() {
        return archived;
    }

    public void setArchived(Boolean archived) {
        this.archived = archived;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getCultureTradition() {
        return cultureTradition;
    }

    public void setCultureTradition(String cultureTradition) {
        this.cultureTradition = cultureTradition;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    public User getDonor() {
        return donor;
    }

    public void setDonor(User donor) {
        this.donor = donor;
    }

}
