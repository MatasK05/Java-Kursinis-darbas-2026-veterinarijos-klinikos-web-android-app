package com.mkam.kursinis.service;

import com.mkam.kursinis.db.Transactions;
import com.mkam.kursinis.model.*;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

//calculates free times from working hours, breaks, time off and reservations
public class AvailabilityService {
    private static final int STEP_MINUTES = 30;

    public record TimeSlot(LocalDateTime start, LocalDateTime end, Long employeeId, String employeeName, int freePlaces) {
    }

    //everything needed for one caretaker on one day
    private record DayPlan(WorkingHours hours, List<TimeOff> timeOffs, List<Reservation> reservations) {
    }

    public List<TimeSlot> freeSlots(Long serviceId, LocalDate date) {
        return Transactions.read(em -> {
            Service service = Transactions.required(em, Service.class, serviceId, "Paslauga");
            return freeSlots(em, service, date);
        });
    }

    public List<TimeSlot> freeSlots(EntityManager em, Service service, LocalDate date) {
        List<TimeSlot> slots = new ArrayList<>();
        if (!service.isAvailable()) return slots;
        for (Employee caretaker : service.getCaretakers()) {
            DayPlan plan = loadDay(em, caretaker, date);
            slots.addAll(slotsForDay(plan, caretaker, service.getDurationMinutes(), date));
        }
        slots.sort(Comparator.comparing(TimeSlot::start));
        return slots;
    }

    private List<TimeSlot> slotsForDay(DayPlan plan, Employee caretaker, int duration, LocalDate date) {
        List<TimeSlot> slots = new ArrayList<>();
        if (plan.hours() == null) return slots;
        LocalDateTime start = date.atTime(plan.hours().getStartTime());
        LocalDateTime dayEnd = date.atTime(plan.hours().getEndTime());
        LocalDateTime now = LocalDateTime.now();
        while (!start.plusMinutes(duration).isAfter(dayEnd)) {
            LocalDateTime end = start.plusMinutes(duration);
            int free = freePlaces(plan, start, end);
            if (free > 0 && start.isAfter(now))
                slots.add(new TimeSlot(start, end, caretaker.getId(), caretaker.getFullName(), free));
            start = start.plusMinutes(STEP_MINUTES);
        }
        return slots;
    }

    //how many more pets fit into this time, 0 when the time is not allowed
    private int freePlaces(DayPlan plan, LocalDateTime start, LocalDateTime end) {
        WorkingHours hours = plan.hours();
        if (hours == null) return 0;
        LocalDate date = start.toLocalDate();
        if (start.isBefore(date.atTime(hours.getStartTime())) || end.isAfter(date.atTime(hours.getEndTime()))) return 0;
        if (hours.getBreakStart() != null) {
            LocalDateTime breakStart = date.atTime(hours.getBreakStart());
            LocalDateTime breakEnd = date.atTime(hours.getBreakEnd());
            if (start.isBefore(breakEnd) && end.isAfter(breakStart)) return 0;
        }
        for (TimeOff timeOff : plan.timeOffs()) {
            if (start.isBefore(timeOff.getEndTime()) && end.isAfter(timeOff.getStartTime())) return 0;
        }
        int busy = 0;
        for (Reservation reservation : plan.reservations()) {
            if (reservation.overlaps(start, end)) busy++;
        }
        return hours.getMaxPets() - busy;
    }

    //used when a reservation is created
    public boolean isFree(EntityManager em, Employee caretaker, LocalDateTime start, LocalDateTime end, Long ignoreReservationId) {
        if (!start.toLocalDate().equals(end.toLocalDate())) return false;
        DayPlan plan = loadDay(em, caretaker, start.toLocalDate());
        if (ignoreReservationId != null) plan.reservations().removeIf(r -> r.getId().equals(ignoreReservationId));
        return freePlaces(plan, start, end) > 0;
    }

    //three small queries per caretaker and day
    private DayPlan loadDay(EntityManager em, Employee caretaker, LocalDate date) {
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();
        List<WorkingHours> hours = em.createQuery(
                        "select w from WorkingHours w where w.employee.id = :id and w.dayOfWeek = :day", WorkingHours.class)
                .setParameter("id", caretaker.getId())
                .setParameter("day", date.getDayOfWeek())
                .getResultList();
        List<TimeOff> timeOffs = em.createQuery(
                        "select t from TimeOff t where t.employee.id = :id and t.startTime < :dayEnd and t.endTime > :dayStart", TimeOff.class)
                .setParameter("id", caretaker.getId())
                .setParameter("dayStart", dayStart)
                .setParameter("dayEnd", dayEnd)
                .getResultList();
        List<Reservation> reservations = em.createQuery(
                        "select r from Reservation r where r.employee.id = :id and r.status in :active"
                                + " and r.startTime < :dayEnd and r.endTime > :dayStart", Reservation.class)
                .setParameter("id", caretaker.getId())
                .setParameter("active", List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED, ReservationStatus.IN_PROGRESS))
                .setParameter("dayStart", dayStart)
                .setParameter("dayEnd", dayEnd)
                .getResultList();
        WorkingHours dayHours = hours.isEmpty() ? null : hours.get(0);
        return new DayPlan(dayHours, timeOffs, new ArrayList<>(reservations));
    }
}
