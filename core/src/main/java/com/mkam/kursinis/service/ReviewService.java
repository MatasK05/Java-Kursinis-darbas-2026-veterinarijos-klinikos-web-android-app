package com.mkam.kursinis.service;

import com.mkam.kursinis.db.AccessDeniedException;
import com.mkam.kursinis.db.RecordConflictException;
import com.mkam.kursinis.db.Transactions;
import com.mkam.kursinis.model.*;
import java.util.List;

public class ReviewService {

    //owner rates the provider, caretaker rates the client and pet
    public Review create(User user, Long reservationId, int rating, Integer petBehaviourRating, String comment) {
        return Transactions.call(em -> {
            Reservation reservation = Transactions.required(em, Reservation.class, reservationId, "Rezervacija");
            boolean isOwner = reservation.getClient().getId().equals(user.getId());
            boolean isCaretaker = reservation.getEmployee().getId().equals(user.getId());
            if (!isOwner && !isCaretaker)
                throw new AccessDeniedException("Atsiliepimą gali palikti tik rezervacijos dalyvis.");
            if (reservation.getStatus() != ReservationStatus.COMPLETED)
                Validation.fail("Atsiliepimą galima palikti tik įvykdytai rezervacijai.");
            long count = em.createQuery("select count(r) from Review r where r.reservation.id = :id and r.author.id = :author", Long.class)
                    .setParameter("id", reservationId)
                    .setParameter("author", user.getId())
                    .getSingleResult();
            if (count > 0) throw new RecordConflictException("Šiai rezervacijai atsiliepimą jau pateikėte.");
            Review review = new Review();
            review.setReservation(reservation);
            review.setAuthor(em.find(User.class, user.getId()));
            review.setRating(rating);
            //only the caretaker rates pet behaviour
            review.setPetBehaviourRating(isCaretaker ? petBehaviourRating : null);
            review.setComment(comment);
            Validation.validate(review);
            em.persist(review);
            return review;
        });
    }

    public List<Review> forReservation(User user, Long reservationId) {
        return Transactions.read(em -> {
            Reservation reservation = Transactions.required(em, Reservation.class, reservationId, "Rezervacija");
            AccessRules.requireReservation(user, reservation);
            return em.createQuery("select r from Review r where r.reservation.id = :id order by r.dateCreated", Review.class)
                    .setParameter("id", reservationId)
                    .getResultList();
        });
    }

    //public reviews about a company
    public List<Review> forCompany(Long companyId) {
        return Transactions.read(em -> em.createQuery("select r from Review r where r.reservation.service.company.id = :id"
                        + " and r.author.id = r.reservation.client.id and r.active = true order by r.dateCreated desc", Review.class)
                .setParameter("id", companyId)
                .getResultList());
    }

    //every review of company reservations, also hidden ones, for the desktop app
    public List<Review> allForCompany(User user, Long companyId) {
        AccessRules.requireCompany(user, companyId);
        return Transactions.read(em -> em.createQuery("select r from Review r where r.reservation.service.company.id = :id"
                        + " order by r.dateCreated desc", Review.class)
                .setParameter("id", companyId)
                .getResultList());
    }

    //admin can hide an unfair review, it is then not counted
    public void setActive(User user, Long reviewId, boolean active) {
        AccessRules.requireAdmin(user);
        Transactions.run(em -> Transactions.required(em, Review.class, reviewId, "Atsiliepimas").setActive(active));
    }
}
