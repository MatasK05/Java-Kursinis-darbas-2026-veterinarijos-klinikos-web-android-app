package com.mkam.kursinis.service;

import com.mkam.kursinis.db.AccessDeniedException;
import com.mkam.kursinis.model.*;

//one place that decides what each role can see and change
public final class AccessRules {
    private AccessRules() {
    }

    public static boolean isAdmin(User user) {
        return user instanceof Admin;
    }

    //company of a manager or caretaker
    public static Company companyOf(User user) {
        if (user instanceof Manager manager) return manager.getCompany();
        if (user instanceof Employee employee) return employee.getCompany();
        return null;
    }

    public static boolean managesCompany(User user, Long companyId) {
        if (isAdmin(user)) return true;
        return user instanceof Manager manager && manager.getCompany().getId().equals(companyId);
    }

    public static boolean canSeeReservation(User user, Reservation reservation) {
        if (isAdmin(user)) return true;
        return isParticipant(user, reservation);
    }

    //owner, assigned caretaker and company manager can chat
    public static boolean isParticipant(User user, Reservation reservation) {
        Long userId = user.getId();
        if (reservation.getClient().getId().equals(userId)) return true;
        if (reservation.getEmployee().getId().equals(userId)) return true;
        return user instanceof Manager manager
                && manager.getCompany().getId().equals(reservation.getService().getCompany().getId());
    }

    //admin, manager of the company or the caretaker himself
    public static boolean canManageEmployee(User user, Employee employee) {
        if (user.getId().equals(employee.getId())) return true;
        return managesCompany(user, employee.getCompany().getId());
    }

    public static void requireReservation(User user, Reservation reservation) {
        if (!canSeeReservation(user, reservation)) throw new AccessDeniedException("Ši rezervacija jums nepriklauso.");
    }

    public static void requireCompany(User user, Long companyId) {
        if (!managesCompany(user, companyId)) throw new AccessDeniedException("Galite valdyti tik savo įmonės duomenis.");
    }

    public static void requireEmployee(User user, Employee employee) {
        if (!canManageEmployee(user, employee)) throw new AccessDeniedException("Negalite keisti šio prižiūrėtojo grafiko.");
    }

    public static void requireAdmin(User user) {
        if (!isAdmin(user)) throw new AccessDeniedException("Šis veiksmas leidžiamas tik administratoriui.");
    }

    public static void requireNotBlocked(User user) {
        if (user.isBlocked()) throw new AccessDeniedException("Jūsų paskyra užblokuota.");
    }
}
