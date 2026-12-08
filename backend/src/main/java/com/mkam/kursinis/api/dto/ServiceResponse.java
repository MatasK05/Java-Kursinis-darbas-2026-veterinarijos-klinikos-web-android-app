package com.mkam.kursinis.api.dto;

import com.mkam.kursinis.model.PetSize;
import com.mkam.kursinis.model.PetSpecies;
import com.mkam.kursinis.model.Service;
import com.mkam.kursinis.service.RatingService.Rating;
import com.mkam.kursinis.service.ServiceSearch.ServiceResult;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public record ServiceResponse(Long id, String name, String description, String type, String typeLabel,
                              BigDecimal price, int durationMinutes, String location, String locationLabel,
                              Long companyId, String companyName, String city, List<String> species, List<String> sizes,
                              boolean available, double rating, long ratingCount, Double distanceKm, long popularity) {

    public static ServiceResponse from(ServiceResult result) {
        return from(result.service(), result.rating(), result.distanceKm(), result.popularity());
    }

    public static ServiceResponse from(Service service, Rating rating, Double distanceKm, long popularity) {
        List<String> species = new ArrayList<>();
        for (PetSpecies item : service.getAllowedSpecies()) species.add(item.toString());
        List<String> sizes = new ArrayList<>();
        for (PetSize item : service.getAllowedSizes()) sizes.add(item.toString());
        return new ServiceResponse(service.getId(), service.getName(), service.getDescription(),
                service.getType().name(), service.getType().toString(), service.getPrice(), service.getDurationMinutes(),
                service.getLocation().name(), service.getLocation().toString(), service.getCompany().getId(),
                service.getCompany().getName(), service.getCompany().getCity(), species, sizes, service.isAvailable(),
                rating.average(), rating.count(), distanceKm, popularity);
    }
}
