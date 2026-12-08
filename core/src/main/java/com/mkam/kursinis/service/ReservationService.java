package com.mkam.kursinis.service;

import com.mkam.kursinis.db.AccessDeniedException;
import com.mkam.kursinis.db.Transactions;
import com.mkam.kursinis.model.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;

public class ReservationService {
    private final AvailabilityService availability = new AvailabilityService();

    //each role sees only its own reservations
    public List<Reservation> listFor(User user, ReservationStatus status) {
        return Transactions.read(em -> {
            String jpql = "select r from Reservation r where 1 = 1";
            if (user instanceof Client) jpql += " and r.client.id = :userId";
            else if (user instanceof Employee) jpql += " and r.employee.id = :userId";
            else if (user instanceof Manager) jpql += " and r.service.company.id = :companyId";
            if (status != null) jpql += " and r.status = :status";
            TypedQuery<Reservation> query = em.createQuery(jpql + " order by r.startTime desc", Reservation.class);
            if (user instanceof Client || user instanceof Employee) query.setParameter("userId", user.getId());
            if (user instanceof Manager manager) query.setParameter("companyId", manager.getCompany().getId());
            if (status != null) query.setParameter("status", status);
            return query.getResultList();
        });
    }

    public Reservation find(User user, Long id) {
        Reservation reservation = Transactions.read(em -> Transactions.required(em, Reservation.class, id, "Rezervacija"));
        AccessRules.requireReservation(user, reservation);
        return reservation;
    }

    //reservation history of one service
    public List<Reservation> historyForService(User user, Long serviceId) {
        return Transactions.read(em -> {
            Service service = Transactions.required(em, Service.class, serviceId, "Paslauga");
            AccessRules.requireCompany(user, service.getCompany().getId());
            return em.createQuery("select r from Reservation r where r.service.id = :id order by r.startTime desc", Reservation.class)
                    .setParameter("id", serviceId)
                    .getResultList();
        });
    }

    //owner books a service, caretaker can be chosen automatically
    public Reservation create(User user, Long petId, Long serviceId, Long employeeId, LocalDateTime start, String notes) {
        return Transactions.call(em -> {
            Client client = em.find(Client.class, user.getId());
            if (client == null) throw new AccessDeniedException("Rezervuoti gali tik gyvūno savininkas.");
            AccessRules.requireNotBlocked(client);
            Pet pet = Transactions.required(em, Pet.class, petId, "Gyvūnas");
            if (!pet.getOwner().getId().equals(client.getId())) throw new AccessDeniedException("Šis gyvūnas jums nepriklauso.");
            Service service = Transactions.required(em, Service.class, serviceId, "Paslauga");
            checkServiceFitsPet(service, pet);
            if (start == null || !start.isAfter(LocalDateTime.now())) Validation.fail("Pasirinkite būsimą laiką.");
            LocalDateTime end = start.plusMinutes(service.getDurationMinutes());
            Employee caretaker = chooseCaretaker(em, service, employeeId, start, end);
            Reservation reservation = new Reservation();
            reservation.setClient(client);
            reservation.setPet(pet);
            reservation.setService(service);
            reservation.setEmployee(caretaker);
            reservation.setStartTime(start);
            reservation.setEndTime(end);
            reservation.setStatus(ReservationStatus.PENDING);
            reservation.setNotes(notes);
            Validation.validate(reservation);
            em.persist(reservation);
            return reservation;
        });
    }

    private void checkServiceFitsPet(Service service, Pet pet) {
        if (!service.isAvailable()) Validation.fail("Paslauga šiuo metu neteikiama.");
        if (!service.getAllowedSpecies().contains(pet.getSpecies()))
            Validation.fail("Ši paslauga neteikiama gyvūno rūšiai: " + pet.getSpecies() + ".");
        if (!service.getAllowedSizes().contains(pet.getSize()))
            Validation.fail("Ši paslauga neteikiama tokio dydžio gyvūnams: " + pet.getSize() + ".");
    }

    private Employee chooseCaretaker(EntityManager em, Service service, Long employeeId, LocalDateTime start, LocalDateTime end) {
        for (Employee caretaker : service.getCaretakers()) {
            if (employeeId != null && !caretaker.getId().equals(employeeId)) continue;
            //lock the caretaker so two bookings can not take the last place at once
            em.find(Employee.class, caretaker.getId(), LockModeType.PESSIMISTIC_WRITE);
            if (availability.isFree(em, caretaker, start, end, null)) return caretaker;
        }
        throw new IllegalArgumentException("Pasirinktas laikas užimtas arba nepatenka į darbo laiką. Pasirinkite kitą laiką.");
    }

    public Reservation changeStatus(User user, Long id, ReservationStatus next) {
        return Transactions.call(em -> {
            Reservation reservation = Transactions.required(em, Reservation.class, id, "Rezervacija");
            AccessRules.requireReservation(user, reservation);
            checkStatusRights(user, reservation, next);
            if (!reservation.getStatus().canChangeTo(next))
                Validation.fail("Būsenos „" + reservation.getStatus() + "“ negalima pakeisti į „" + next + "“.");
            reservation.setStatus(next);
            return reservation;
        });
    }

    //who may move the reservation to the next status
    private void checkStatusRights(User user, Reservation reservation, ReservationStatus next) {
        boolean isOwner = reservation.getClient().getId().equals(user.getId());
        boolean isProvider = AccessRules.isAdmin(user) || !isOwner;
        if (next == ReservationStatus.CANCELLED) return;
        if (!isProvider) throw new AccessDeniedException("Šią būseną gali nustatyti tik paslaugos teikėjas.");
    }

    //admin edit from the desktop app, checks the calendar too
    public Reservation saveByAdmin(User user, Reservation reservation) {
        AccessRules.requireAdmin(user);
        Validation.validate(reservation);
        return Transactions.call(em -> {
            Employee caretaker = Transactions.required(em, Employee.class, reservation.getEmployee().getId(), "Prižiūrėtojas");
            boolean active = reservation.getStatus().isActive();
            if (active && !availability.isFree(em, caretaker, reservation.getStartTime(), reservation.getEndTime(), reservation.getId()))
                Validation.fail("Prižiūrėtojas tuo metu nedirba arba yra užimtas.");
            return em.merge(reservation);
        });
    }
}
