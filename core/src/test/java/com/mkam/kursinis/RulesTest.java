package com.mkam.kursinis;

import com.mkam.kursinis.model.*;
import com.mkam.kursinis.service.Passwords;
import com.mkam.kursinis.service.ServiceSearch;
import com.mkam.kursinis.service.Validation;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class RulesTest {

    @Test
    void statusChanges() {
        assertTrue(ReservationStatus.PENDING.canChangeTo(ReservationStatus.CONFIRMED));
        assertTrue(ReservationStatus.CONFIRMED.canChangeTo(ReservationStatus.IN_PROGRESS));
        assertTrue(ReservationStatus.IN_PROGRESS.canChangeTo(ReservationStatus.COMPLETED));
        assertFalse(ReservationStatus.PENDING.canChangeTo(ReservationStatus.COMPLETED));
        assertFalse(ReservationStatus.COMPLETED.canChangeTo(ReservationStatus.CANCELLED));
        assertFalse(ReservationStatus.CANCELLED.isActive());
    }

    @Test
    void passwordHash() {
        String hash = Passwords.hash("Slaptas123");
        assertNotEquals("Slaptas123", hash);
        assertTrue(Passwords.matches("Slaptas123", hash));
        assertFalse(Passwords.matches("kitas", hash));
    }

    @Test
    void serviceValidation() {
        Service service = new Service();
        service.setName("  Kirpimas ");
        service.setCompany(new Company());
        service.setType(ServiceType.GROOMING);
        service.setLocation(ServiceLocation.AT_PROVIDER);
        service.setPrice(new BigDecimal("-1"));
        service.setDurationMinutes(60);
        assertThrows(IllegalArgumentException.class, () -> Validation.validate(service));
        service.setPrice(new BigDecimal("10.50"));
        assertThrows(IllegalArgumentException.class, () -> Validation.validate(service));
        service.getAllowedSpecies().add(PetSpecies.DOG);
        service.getAllowedSizes().add(PetSize.LARGE);
        Validation.validate(service);
        assertEquals("Kirpimas", service.getName());
    }

    @Test
    void breakMustBeInsideWorkingTime() {
        WorkingHours hours = new WorkingHours();
        hours.setEmployee(new Employee());
        hours.setDayOfWeek(java.time.DayOfWeek.MONDAY);
        hours.setStartTime(LocalTime.of(9, 0));
        hours.setEndTime(LocalTime.of(17, 0));
        hours.setBreakStart(LocalTime.of(18, 0));
        hours.setBreakEnd(LocalTime.of(19, 0));
        assertThrows(IllegalArgumentException.class, () -> Validation.validate(hours));
    }

    @Test
    void distance() {
        double vilniusKaunas = ServiceSearch.distanceKm(54.6872, 25.2797, 54.8985, 23.9036);
        assertEquals(91, vilniusKaunas, 3);
    }
}
