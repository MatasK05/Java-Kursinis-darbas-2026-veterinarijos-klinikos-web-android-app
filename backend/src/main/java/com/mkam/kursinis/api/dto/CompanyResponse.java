package com.mkam.kursinis.api.dto;

import com.mkam.kursinis.model.Company;
import com.mkam.kursinis.service.RatingService.Rating;
import java.util.List;

public record CompanyResponse(Long id, String name, String description, String webSite, String phoneNumber,
                              String address, String city, double rating, long ratingCount,
                              List<ServiceResponse> services, List<ReviewResponse> reviews) {
    public static CompanyResponse from(Company company, Rating rating, List<ServiceResponse> services,
                                       List<ReviewResponse> reviews) {
        String address = company.getAddress() == null ? null : company.getAddress().toString();
        return new CompanyResponse(company.getId(), company.getName(), company.getDescription(), company.getWebSite(),
                company.getPhoneNumber(), address, company.getCity(), rating.average(), rating.count(), services, reviews);
    }
}
