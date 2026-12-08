package com.mkam.kursinis.service;

import com.mkam.kursinis.db.Transactions;
import com.mkam.kursinis.model.Employee;
import com.mkam.kursinis.model.TimeOff;
import com.mkam.kursinis.model.User;
import com.mkam.kursinis.model.WorkingHours;
import java.util.Comparator;
import java.util.List;

//working days, hours, breaks, vacations and blocked times of a caretaker
public class ScheduleService {
    private final DataStore store = new DataStore();

    public List<WorkingHours> hours(User user, Long employeeId) {
        requireEmployee(user, employeeId);
        List<WorkingHours> hours = Transactions.read(em -> em.createQuery(
                        "select w from WorkingHours w where w.employee.id = :id", WorkingHours.class)
                .setParameter("id", employeeId)
                .getResultList());
        //enum is stored as text, so sort by real weekday order here
        hours.sort(Comparator.comparing(WorkingHours::getDayOfWeek));
        return hours;
    }

    public List<TimeOff> timeOff(User user, Long employeeId) {
        requireEmployee(user, employeeId);
        return Transactions.read(em -> em.createQuery(
                        "select t from TimeOff t where t.employee.id = :id order by t.startTime", TimeOff.class)
                .setParameter("id", employeeId)
                .getResultList());
    }

    public WorkingHours saveHours(User user, WorkingHours hours) {
        requireEmployee(user, hours.getEmployee().getId());
        return store.save(hours);
    }

    public TimeOff saveTimeOff(User user, TimeOff timeOff) {
        requireEmployee(user, timeOff.getEmployee().getId());
        return store.save(timeOff);
    }

    public void deleteHours(User user, Long id) {
        WorkingHours hours = store.find(WorkingHours.class, id);
        requireEmployee(user, hours.getEmployee().getId());
        store.delete(WorkingHours.class, id);
    }

    public void deleteTimeOff(User user, Long id) {
        TimeOff timeOff = store.find(TimeOff.class, id);
        requireEmployee(user, timeOff.getEmployee().getId());
        store.delete(TimeOff.class, id);
    }

    private void requireEmployee(User user, Long employeeId) {
        Employee employee = store.find(Employee.class, employeeId);
        AccessRules.requireEmployee(user, employee);
    }
}
