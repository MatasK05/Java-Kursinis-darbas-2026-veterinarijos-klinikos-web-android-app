package com.mkam.kursinis.model;

import java.util.List;

public class Company {
    public Long id;
    public String name;
    public String description;
    public String webSite;
    public String phoneNumber;
    public String address;
    public String city;
    public double rating;
    public long ratingCount;
    public List<ServiceItem> services;
    public List<Review> reviews;
}
