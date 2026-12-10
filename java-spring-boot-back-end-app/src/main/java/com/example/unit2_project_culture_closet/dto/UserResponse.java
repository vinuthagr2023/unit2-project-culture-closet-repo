package com.example.unit2_project_culture_closet.dto;

public class UserResponse {
    private Long id;
    private String fullName;
    private String email;
    private String phoneNo;

    public UserResponse(Long id, String fullName,
                        String email, String phoneNo) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phoneNo = phoneNo;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNo() {
        return phoneNo;
    }
}
