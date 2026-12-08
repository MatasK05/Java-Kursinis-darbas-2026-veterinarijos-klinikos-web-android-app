package com.mkam.kursinis.service;

import com.mkam.kursinis.db.AccessDeniedException;
import com.mkam.kursinis.db.Transactions;
import com.mkam.kursinis.model.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//chat attached to a reservation
public class MessageService {
    private static final String UNREAD_FOR_USER = " m.readAt is null and m.sender.id <> :userId"
            + " and (m.recipient is null or m.recipient.id = :userId)";

    //opening the chat marks messages for this user as read
    public List<Message> openChat(User user, Long reservationId) {
        return Transactions.call(em -> {
            Reservation reservation = Transactions.required(em, Reservation.class, reservationId, "Rezervacija");
            AccessRules.requireReservation(user, reservation);
            List<Message> messages = em.createQuery("select m from Message m where m.reservation.id = :id order by m.sentAt",
                            Message.class)
                    .setParameter("id", reservationId)
                    .getResultList();
            //returned list keeps unread state, so the screen can highlight new messages
            if (AccessRules.isParticipant(user, reservation)) {
                em.createQuery("update Message m set m.readAt = :now where m.reservation.id = :id and" + UNREAD_FOR_USER)
                        .setParameter("now", LocalDateTime.now())
                        .setParameter("id", reservationId)
                        .setParameter("userId", user.getId())
                        .executeUpdate();
            }
            return messages;
        });
    }

    public boolean isUnreadFor(User user, Message message) {
        if (message.getReadAt() != null || message.getSender().getId().equals(user.getId())) return false;
        return message.getRecipient() == null || message.getRecipient().getId().equals(user.getId());
    }

    //unread count per reservation, one query
    public Map<Long, Long> unreadCounts(User user) {
        return Transactions.read(em -> {
            List<Object[]> rows = em.createQuery("select m.reservation.id, count(m) from Message m where"
                            + UNREAD_FOR_USER + " group by m.reservation.id", Object[].class)
                    .setParameter("userId", user.getId())
                    .getResultList();
            Map<Long, Long> result = new HashMap<>();
            for (Object[] row : rows) result.put((Long) row[0], (Long) row[1]);
            return result;
        });
    }

    public Message send(User user, Long reservationId, Long recipientId, String text) {
        return Transactions.call(em -> {
            Reservation reservation = Transactions.required(em, Reservation.class, reservationId, "Rezervacija");
            User sender = Transactions.required(em, User.class, user.getId(), "Siuntėjas");
            if (!AccessRules.isParticipant(sender, reservation))
                throw new AccessDeniedException("Rašyti gali tik rezervacijos dalyviai.");
            AccessRules.requireNotBlocked(sender);
            Message message = new Message();
            message.setReservation(reservation);
            message.setSender(sender);
            if (recipientId != null) {
                User recipient = Transactions.required(em, User.class, recipientId, "Gavėjas");
                if (!AccessRules.isParticipant(recipient, reservation)) Validation.fail("Gavėjas nėra rezervacijos dalyvis.");
                message.setRecipient(recipient);
            }
            message.setText(text);
            Validation.validate(message);
            em.persist(message);
            return message;
        });
    }

    //only the sender can edit
    public Message edit(User user, Long messageId, String text) {
        return Transactions.call(em -> {
            Message message = Transactions.required(em, Message.class, messageId, "Žinutė");
            if (!message.getSender().getId().equals(user.getId()))
                throw new AccessDeniedException("Redaguoti galima tik savo žinutes.");
            message.setText(text);
            Validation.validate(message);
            message.setEdited(true);
            message.setEditedAt(LocalDateTime.now());
            return message;
        });
    }

    //people who can receive a message in this chat
    public List<User> participants(Reservation reservation) {
        return Transactions.read(em -> {
            List<Manager> managers = em.createQuery("select m from Manager m where m.company.id = :id", Manager.class)
                    .setParameter("id", reservation.getService().getCompany().getId())
                    .getResultList();
            List<User> users = new ArrayList<>();
            users.add(reservation.getClient());
            users.add(reservation.getEmployee());
            users.addAll(managers);
            return users;
        });
    }
}
