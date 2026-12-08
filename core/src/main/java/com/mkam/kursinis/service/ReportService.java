package com.mkam.kursinis.service;

import com.mkam.kursinis.db.AccessDeniedException;
import com.mkam.kursinis.db.Transactions;
import com.mkam.kursinis.model.*;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

//what the caretaker did during the service
public class ReportService {

    //report is created on first use
    public ServiceReport getReport(User user, Long reservationId) {
        return Transactions.call(em -> {
            Reservation reservation = loadVisible(em, user, reservationId);
            return findOrCreate(em, reservation);
        });
    }

    //start button: reservation goes in progress
    public ServiceReport start(User user, Long reservationId) {
        return Transactions.call(em -> {
            Reservation reservation = loadEditable(em, user, reservationId);
            if (reservation.getStatus() != ReservationStatus.CONFIRMED)
                Validation.fail("Pradėti galima tik patvirtintą rezervaciją.");
            reservation.setStatus(ReservationStatus.IN_PROGRESS);
            ServiceReport report = findOrCreate(em, reservation);
            report.setActualStart(LocalDateTime.now());
            return report;
        });
    }

    //finish button: reservation is completed
    public ServiceReport finish(User user, Long reservationId) {
        return Transactions.call(em -> {
            Reservation reservation = loadEditable(em, user, reservationId);
            if (reservation.getStatus() != ReservationStatus.IN_PROGRESS)
                Validation.fail("Baigti galima tik vykdomą rezervaciją.");
            reservation.setStatus(ReservationStatus.COMPLETED);
            ServiceReport report = findOrCreate(em, reservation);
            if (report.getActualStart() == null) report.setActualStart(reservation.getStartTime());
            report.setActualEnd(LocalDateTime.now());
            return report;
        });
    }

    public ServiceReport save(User user, Long reservationId, String description, BigDecimal walkedKm, boolean fed,
                              LocalDateTime actualStart, LocalDateTime actualEnd) {
        return Transactions.call(em -> {
            Reservation reservation = loadEditable(em, user, reservationId);
            ServiceReport report = findOrCreate(em, reservation);
            report.setDescription(description);
            //distance only makes sense for walking
            boolean walking = reservation.getService().getType() == ServiceType.WALKING;
            report.setWalkedKm(walking ? walkedKm : null);
            report.setFed(fed);
            if (actualStart != null) report.setActualStart(actualStart);
            if (actualEnd != null) report.setActualEnd(actualEnd);
            Validation.validate(report);
            return report;
        });
    }

    public ReportPhoto addPhoto(User user, Long reservationId, String fileName, byte[] data) {
        return Transactions.call(em -> {
            Reservation reservation = loadEditable(em, user, reservationId);
            ReportPhoto photo = new ReportPhoto();
            photo.setReport(findOrCreate(em, reservation));
            photo.setFileName(fileName);
            photo.setData(data);
            Validation.validate(photo);
            em.persist(photo);
            return photo;
        });
    }

    public List<ReportPhoto> photos(User user, Long reservationId) {
        return Transactions.read(em -> {
            loadVisible(em, user, reservationId);
            return em.createQuery("select p from ReportPhoto p where p.report.reservation.id = :id order by p.id", ReportPhoto.class)
                    .setParameter("id", reservationId)
                    .getResultList();
        });
    }

    public ReportPhoto photo(User user, Long photoId) {
        return Transactions.read(em -> {
            ReportPhoto photo = Transactions.required(em, ReportPhoto.class, photoId, "Nuotrauka");
            AccessRules.requireReservation(user, photo.getReport().getReservation());
            return photo;
        });
    }

    public Incident addIncident(User user, Long reservationId, String description) {
        return Transactions.call(em -> {
            Reservation reservation = loadEditable(em, user, reservationId);
            Incident incident = new Incident();
            incident.setReservation(reservation);
            incident.setReportedBy(em.find(User.class, user.getId()));
            incident.setDescription(description);
            incident.setStatus(IncidentStatus.ONGOING);
            Validation.validate(incident);
            em.persist(incident);
            return incident;
        });
    }

    public List<Incident> incidents(User user, Long reservationId) {
        return Transactions.read(em -> {
            loadVisible(em, user, reservationId);
            return em.createQuery("select i from Incident i where i.reservation.id = :id order by i.dateCreated", Incident.class)
                    .setParameter("id", reservationId)
                    .getResultList();
        });
    }

    public Incident changeIncident(User user, Long incidentId, IncidentStatus status) {
        return Transactions.call(em -> {
            Incident incident = Transactions.required(em, Incident.class, incidentId, "Incidentas");
            loadEditable(em, user, incident.getReservation().getId());
            incident.setStatus(status);
            return incident;
        });
    }

    private ServiceReport findOrCreate(EntityManager em, Reservation reservation) {
        List<ServiceReport> found = em.createQuery("select s from ServiceReport s where s.reservation.id = :id", ServiceReport.class)
                .setParameter("id", reservation.getId())
                .getResultList();
        if (!found.isEmpty()) return found.get(0);
        ServiceReport report = new ServiceReport();
        report.setReservation(reservation);
        em.persist(report);
        return report;
    }

    private Reservation loadVisible(EntityManager em, User user, Long reservationId) {
        Reservation reservation = Transactions.required(em, Reservation.class, reservationId, "Rezervacija");
        AccessRules.requireReservation(user, reservation);
        return reservation;
    }

    //caretaker of the reservation, company manager or admin
    private Reservation loadEditable(EntityManager em, User user, Long reservationId) {
        Reservation reservation = loadVisible(em, user, reservationId);
        if (reservation.getClient().getId().equals(user.getId()))
            throw new AccessDeniedException("Ataskaitą pildo prižiūrėtojas.");
        return reservation;
    }
}
