package com.mkam.kursinis.model;

import java.util.List;

//named ServiceItem because android already has a Service class
public class ServiceItem {
    public Long id;
    public String name;
    public String description;
    public String type;
    public String typeLabel;
    public double price;
    public int durationMinutes;
    public String location;
    public String locationLabel;
    public Long companyId;
    public String companyName;
    public String city;
    public List<String> species;
    public List<String> sizes;
    public boolean available;
    public double rating;
    public long ratingCount;
    public Double distanceKm;
    public long popularity;
}
