package com.mkam.kursinis.db;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.function.Consumer;
import java.util.function.Function;

public final class Transactions {
    private Transactions() {
    }

    //run changes in one transaction
    public static void run(Consumer<EntityManager> operation) {
        call(em -> {
            operation.accept(em);
            return null;
        });
    }

    //same as run, but returns a value
    public static <T> T call(Function<EntityManager, T> operation) {
        try (EntityManager em = Database.getEntityManager()) {
            EntityTransaction transaction = em.getTransaction();
            try {
                transaction.begin();
                T result = operation.apply(em);
                transaction.commit();
                return result;
            } catch (RuntimeException e) {
                //undo changes
                if (transaction.isActive()) transaction.rollback();
                throw e;
            }
        }
    }

    //read without changes
    public static <T> T read(Function<EntityManager, T> operation) {
        try (EntityManager em = Database.getEntityManager()) {
            return operation.apply(em);
        }
    }

    //find or fail
    public static <T> T required(EntityManager em, Class<T> type, Long id, String label) {
        if (id == null) throw new IllegalArgumentException("Pasirinkite: " + label + ".");
        T value = em.find(type, id);
        if (value == null) throw new RecordNotFoundException(label + " nerastas. Atnaujinkite sąrašą.");
        return value;
    }

    //check references
    public static void block(EntityManager em, String jpql, Long id, String message) {
        if (em.createQuery(jpql, Long.class).setParameter("id", id).getSingleResult() > 0)
            throw new RecordConflictException(message);
    }
}
