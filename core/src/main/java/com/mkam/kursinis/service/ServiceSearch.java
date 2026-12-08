package com.mkam.kursinis.service;

import com.mkam.kursinis.db.Transactions;
import com.mkam.kursinis.model.Address;
import com.mkam.kursinis.model.Service;
import com.mkam.kursinis.service.AvailabilityService.TimeSlot;
import com.mkam.kursinis.service.RatingService.Rating;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//service search: simple fields in JPQL, the rest in plain Java
public class ServiceSearch {
    private final RatingService ratings = new RatingService();
    private final AvailabilityService availability = new AvailabilityService();

    public record ServiceResult(Service service, Rating rating, Double distanceKm, long popularity, int freeSlots) {
    }

    public List<ServiceResult> search(ServiceFilter filter) {
        return Transactions.read(em -> {
            List<Service> services = prefilter(em, filter);
            Map<Long, Rating> companyRatings = ratings.companyRatings(em);
            Map<Long, Long> popularity = ratings.popularity(em);
            List<ServiceResult> results = new ArrayList<>();
            for (Service service : services) {
                ServiceResult result = check(em, service, filter, companyRatings, popularity);
                if (result != null) results.add(result);
            }
            results.sort(comparator(filter.sort));
            return results;
        });
    }

    private List<Service> prefilter(EntityManager em, ServiceFilter filter) {
        StringBuilder jpql = new StringBuilder("select s from Service s where s.active = true");
        Map<String, Object> parameters = new HashMap<>();
        if (filter.availableOnly) jpql.append(" and s.temporarilyUnavailable = false");
        if (filter.type != null) {
            jpql.append(" and s.type = :type");
            parameters.put("type", filter.type);
        }
        if (filter.minPrice != null) {
            jpql.append(" and s.price >= :minPrice");
            parameters.put("minPrice", filter.minPrice);
        }
        if (filter.maxPrice != null) {
            jpql.append(" and s.price <= :maxPrice");
            parameters.put("maxPrice", filter.maxPrice);
        }
        if (filter.city != null && !filter.city.isBlank()) {
            jpql.append(" and lower(s.company.address.city) = :city");
            parameters.put("city", filter.city.trim().toLowerCase());
        }
        if (filter.species != null) {
            jpql.append(" and :species member of s.allowedSpecies");
            parameters.put("species", filter.species);
        }
        if (filter.size != null) {
            jpql.append(" and :size member of s.allowedSizes");
            parameters.put("size", filter.size);
        }
        if (filter.maxDuration != null) {
            jpql.append(" and s.durationMinutes <= :duration");
            parameters.put("duration", filter.maxDuration);
        }
        if (filter.location != null) {
            jpql.append(" and s.location = :location");
            parameters.put("location", filter.location);
        }
        TypedQuery<Service> query = em.createQuery(jpql.toString(), Service.class);
        for (Map.Entry<String, Object> parameter : parameters.entrySet()) {
            query.setParameter(parameter.getKey(), parameter.getValue());
        }
        return query.getResultList();
    }

    //null means the service does not match
    private ServiceResult check(EntityManager em, Service service, ServiceFilter filter,
                                Map<Long, Rating> companyRatings, Map<Long, Long> popularity) {
        Rating rating = companyRatings.getOrDefault(service.getCompany().getId(), new Rating(0, 0));
        if (filter.minRating != null && (rating.count() == 0 || rating.average() < filter.minRating)) return null;
        Double distance = distanceTo(service, filter);
        if (filter.maxDistanceKm != null && (distance == null || distance > filter.maxDistanceKm)) return null;
        int freeSlots = -1;
        if (filter.date != null) {
            freeSlots = countSlots(availability.freeSlots(em, service, filter.date), filter);
            if (freeSlots == 0) return null;
        }
        long count = popularity.getOrDefault(service.getId(), 0L);
        return new ServiceResult(service, rating, distance, count, freeSlots);
    }

    //slots that start from the chosen time
    private int countSlots(List<TimeSlot> slots, ServiceFilter filter) {
        int count = 0;
        for (TimeSlot slot : slots) {
            if (filter.time == null || !slot.start().toLocalTime().isBefore(filter.time)) count++;
        }
        return count;
    }

    private Double distanceTo(Service service, ServiceFilter filter) {
        Address address = service.getCompany().getAddress();
        if (filter.latitude == null || filter.longitude == null) return null;
        if (address == null || address.getLatitude() == null || address.getLongitude() == null) return null;
        return distanceKm(filter.latitude, filter.longitude, address.getLatitude(), address.getLongitude());
    }

    //haversine formula
    public static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double earthRadius = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return earthRadius * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private Comparator<ServiceResult> comparator(SortOption sort) {
        if (sort == SortOption.DISTANCE) {
            //services without distance go to the end
            return Comparator.comparing(ServiceResult::distanceKm, Comparator.nullsLast(Comparator.naturalOrder()));
        }
        if (sort == SortOption.RATING) {
            return Comparator.comparingDouble((ServiceResult r) -> r.rating().average()).reversed();
        }
        if (sort == SortOption.POPULARITY) {
            return Comparator.comparingLong(ServiceResult::popularity).reversed();
        }
        return Comparator.comparing((ServiceResult r) -> r.service().getPrice());
    }
}
