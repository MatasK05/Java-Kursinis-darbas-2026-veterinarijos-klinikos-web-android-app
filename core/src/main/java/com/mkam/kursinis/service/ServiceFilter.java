package com.mkam.kursinis.service;

import com.mkam.kursinis.model.PetSize;
import com.mkam.kursinis.model.PetSpecies;
import com.mkam.kursinis.model.ServiceLocation;
import com.mkam.kursinis.model.ServiceType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

//search parameters, empty field means "any"
public class ServiceFilter {
    public ServiceType type;
    public BigDecimal minPrice;
    public BigDecimal maxPrice;
    public String city;
    public Double maxDistanceKm;
    public Double latitude;
    public Double longitude;
    public LocalDate date;
    public LocalTime time;
    public PetSpecies species;
    public PetSize size;
    public Integer maxDuration;
    public Double minRating;
    public ServiceLocation location;
    public boolean availableOnly = true;
    public SortOption sort = SortOption.PRICE;
}
