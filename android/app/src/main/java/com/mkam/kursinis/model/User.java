package com.mkam.kursinis.model;

//gson fills the fields from the json answer
public class User {
    public Long id;
    public String username;
    public String name;
    public String surname;
    public String email;
    public String phoneNumber;
    public String role;
    public String roleLabel;
    public Long companyId;
    public String city;

    public String getFullName() {
        return name + " " + surname;
    }
}
