package com.mkam.kursinis.service;

import com.mkam.kursinis.db.Transactions;
import com.mkam.kursinis.model.ReservationStatus;
import jakarta.persistence.EntityManager;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//average ratings are calculated only from active reviews
public class RatingService {

    public record Rating(double average, long count) {
        @Override
        public String toString() {
            if (count == 0) return "nėra įvertinimų";
            return String.format("%.1f / 5 (%d)", average, count);
        }
    }

    //reviews written by owners about companies
    public Map<Long, Rating> companyRatings(EntityManager em) {
        return group(em, "select r.reservation.service.company.id, avg(r.rating), count(r) from Review r"
                + " where r.active = true and r.author.id = r.reservation.client.id"
                + " group by r.reservation.service.company.id");
    }

    //reviews written by owners about caretakers
    public Map<Long, Rating> caretakerRatings(EntityManager em) {
        return group(em, "select r.reservation.employee.id, avg(r.rating), count(r) from Review r"
                + " where r.active = true and r.author.id = r.reservation.client.id"
                + " group by r.reservation.employee.id");
    }

    //reviews written by caretakers about clients
    public Map<Long, Rating> clientRatings(EntityManager em) {
        return group(em, "select r.reservation.client.id, avg(r.rating), count(r) from Review r"
                + " where r.active = true and r.author.id = r.reservation.employee.id"
                + " group by r.reservation.client.id");
    }

    //completed reservations per service
    public Map<Long, Long> popularity(EntityManager em) {
        List<Object[]> rows = em.createQuery("select r.service.id, count(r) from Reservation r"
                        + " where r.status = :status group by r.service.id", Object[].class)
                .setParameter("status", ReservationStatus.COMPLETED)
                .getResultList();
        Map<Long, Long> result = new HashMap<>();
        for (Object[] row : rows) result.put((Long) row[0], (Long) row[1]);
        return result;
    }

    public Rating companyRating(Long companyId) {
        return Transactions.read(em -> companyRatings(em).getOrDefault(companyId, new Rating(0, 0)));
    }

    public Rating caretakerRating(Long employeeId) {
        return Transactions.read(em -> caretakerRatings(em).getOrDefault(employeeId, new Rating(0, 0)));
    }

    public Rating clientRating(Long clientId) {
        return Transactions.read(em -> clientRatings(em).getOrDefault(clientId, new Rating(0, 0)));
    }

    private Map<Long, Rating> group(EntityManager em, String jpql) {
        List<Object[]> rows = em.createQuery(jpql, Object[].class).getResultList();
        Map<Long, Rating> result = new HashMap<>();
        for (Object[] row : rows) {
            Long id = (Long) row[0];
            double average = ((Number) row[1]).doubleValue();
            long count = (Long) row[2];
            result.put(id, new Rating(average, count));
        }
        return result;
    }
}
