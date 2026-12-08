package com.mkam.kursinis.api;

import com.mkam.kursinis.api.dto.ServiceResponse;
import com.mkam.kursinis.api.dto.SlotResponse;
import com.mkam.kursinis.model.*;
import com.mkam.kursinis.service.*;
import com.mkam.kursinis.service.AvailabilityService.TimeSlot;
import com.mkam.kursinis.service.ServiceSearch.ServiceResult;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/services")
public class ServiceController {
    private final ServiceSearch search = new ServiceSearch();
    private final AvailabilityService availability = new AvailabilityService();
    private final RatingService ratings = new RatingService();
    private final DataStore store = new DataStore();
    private final SessionTokens tokens;

    public ServiceController(SessionTokens tokens) {
        this.tokens = tokens;
    }

    //every filter is an optional request parameter
    @GetMapping("/search")
    public List<ServiceResponse> search(
            @RequestHeader(name = "Authorization", required = false) String token,
            @RequestParam(name = "type", required = false) ServiceType type,
            @RequestParam(name = "minPrice", required = false) BigDecimal minPrice,
            @RequestParam(name = "maxPrice", required = false) BigDecimal maxPrice,
            @RequestParam(name = "city", required = false) String city,
            @RequestParam(name = "maxDistanceKm", required = false) Double maxDistanceKm,
            @RequestParam(name = "latitude", required = false) Double latitude,
            @RequestParam(name = "longitude", required = false) Double longitude,
            @RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(name = "time", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time,
            @RequestParam(name = "species", required = false) PetSpecies species,
            @RequestParam(name = "size", required = false) PetSize size,
            @RequestParam(name = "maxDuration", required = false) Integer maxDuration,
            @RequestParam(name = "minRating", required = false) Double minRating,
            @RequestParam(name = "location", required = false) ServiceLocation location,
            @RequestParam(name = "availableOnly", defaultValue = "true") boolean availableOnly,
            @RequestParam(name = "sort", defaultValue = "PRICE") SortOption sort) {
        User user = tokens.currentUser(token);
        ServiceFilter filter = new ServiceFilter();
        filter.type = type;
        filter.minPrice = minPrice;
        filter.maxPrice = maxPrice;
        filter.city = city;
        filter.maxDistanceKm = maxDistanceKm;
        filter.latitude = latitude;
        filter.longitude = longitude;
        //owner location from profile when the phone did not send it
        if (latitude == null && user instanceof Client client) {
            filter.latitude = client.getLatitude();
            filter.longitude = client.getLongitude();
        }
        filter.date = date;
        filter.time = time;
        filter.species = species;
        filter.size = size;
        filter.maxDuration = maxDuration;
        filter.minRating = minRating;
        filter.location = location;
        filter.availableOnly = availableOnly;
        filter.sort = sort;
        List<ServiceResponse> result = new ArrayList<>();
        for (ServiceResult item : search.search(filter)) result.add(ServiceResponse.from(item));
        return result;
    }

    @GetMapping("/{id}")
    public ServiceResponse get(@RequestHeader(name = "Authorization", required = false) String token,
                               @PathVariable("id") Long id) {
        tokens.currentUser(token);
        Service service = store.find(Service.class, id);
        return ServiceResponse.from(service, ratings.companyRating(service.getCompany().getId()), null, 0);
    }

    @GetMapping("/{id}/slots")
    public List<SlotResponse> slots(@RequestHeader(name = "Authorization", required = false) String token,
                                    @PathVariable("id") Long id,
                                    @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        tokens.currentUser(token);
        List<SlotResponse> result = new ArrayList<>();
        for (TimeSlot slot : availability.freeSlots(id, date)) result.add(SlotResponse.from(slot));
        return result;
    }
}
