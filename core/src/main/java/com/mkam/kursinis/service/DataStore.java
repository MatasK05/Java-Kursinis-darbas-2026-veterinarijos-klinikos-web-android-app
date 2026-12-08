package com.mkam.kursinis.service;

import com.mkam.kursinis.model.*;
import com.mkam.kursinis.db.Transactions;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Locale;

//generic CRUD for every entity, used by the admin view
public class DataStore {

    //allowed entities and their search fields
    private String searchFields(Class<?> type) {
        if (User.class.isAssignableFrom(type)) return "concat(e.username, ' ', e.name, ' ', e.surname)";
        if (type == Address.class) return "concat(e.street, ' ', e.city, ' ', e.country)";
        if (type == Company.class) return "concat(e.name, ' ', e.companyCode)";
        if (type == Pet.class) return "concat(e.name, ' ', e.owner.username)";
        if (type == Service.class) return "concat(e.name, ' ', e.company.name)";
        if (type == WorkingHours.class || type == TimeOff.class) return "concat(e.employee.name, ' ', e.employee.surname)";
        if (type == Reservation.class) return "concat(e.client.username, ' ', e.pet.name, ' ', e.service.name)";
        if (type == Message.class) return "e.text";
        if (type == ServiceReport.class) return "coalesce(e.description, '')";
        if (type == ReportPhoto.class) return "e.fileName";
        if (type == Incident.class) return "e.description";
        if (type == Review.class) return "concat(e.author.username, ' ', coalesce(e.comment, ''))";
        if (type == Comment.class) return "concat(e.author.username, ' ', e.text)";
        throw new IllegalArgumentException("Nežinomas įrašo tipas.");
    }

    //full or filtered list
    public <T> List<T> list(Class<T> type, String filter) {
        String fields = searchFields(type);
        String text = filter == null ? "" : filter.trim().toLowerCase(Locale.ROOT);
        String jpql = "select e from " + type.getSimpleName() + " e";
        if (!text.isEmpty()) jpql += " where lower(" + fields + ") like :filter";
        String query = jpql + " order by e.id";
        return Transactions.read(em -> {
            TypedQuery<T> typed = em.createQuery(query, type);
            if (!text.isEmpty()) typed.setParameter("filter", "%" + text + "%");
            return typed.getResultList();
        });
    }

    public <T> T find(Class<T> type, Long id) {
        searchFields(type);
        return Transactions.read(em -> Transactions.required(em, type, id, "Įrašas"));
    }

    //create or update
    public <T extends Identifiable> T save(T value) {
        Validation.validate(value);
        if (value instanceof User user) hashPassword(user);
        T saved = Transactions.call(em -> {
            T merged = em.merge(value);
            em.flush();
            return merged;
        });
        value.setId(saved.getId());
        return saved;
    }

    private void hashPassword(User user) {
        String password = user.getNewPassword();
        if (password != null && !password.isBlank()) user.setPasswordHash(Passwords.hash(password));
        user.setNewPassword(null);
    }

    //returns false when the record was only deactivated
    public boolean delete(Class<?> type, Long id) {
        searchFields(type);
        return Transactions.call(em -> {
            Object value = Transactions.required(em, type, id, "Įrašas");
            if (value instanceof Service service) {
                long count = em.createQuery("select count(r) from Reservation r where r.service.id = :id", Long.class)
                        .setParameter("id", id).getSingleResult();
                //service with reservations is only marked inactive
                if (count > 0) {
                    service.setActive(false);
                    return false;
                }
            }
            if (value instanceof ServiceReport) {
                em.createQuery("delete from ReportPhoto p where p.report.id = :id").setParameter("id", id).executeUpdate();
            }
            if (value instanceof Comment) {
                Transactions.block(em, "select count(c) from Comment c where c.parent.id = :id", id,
                        "Komentaras turi atsakymų. Jį galima pažymėti kaip pašalintą.");
            }
            em.remove(value);
            em.flush();
            return true;
        });
    }
}
