package com.mkam.kursinis.api;

import com.mkam.kursinis.api.dto.*;
import com.mkam.kursinis.db.AccessDeniedException;
import com.mkam.kursinis.model.*;
import com.mkam.kursinis.service.ScheduleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

//caretaker edits own working time from the phone
@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {
    private final ScheduleService schedule = new ScheduleService();
    private final SessionTokens tokens;

    public ScheduleController(SessionTokens tokens) {
        this.tokens = tokens;
    }

    private Employee caretaker(String token) {
        User user = tokens.currentUser(token);
        if (!(user instanceof Employee employee)) throw new AccessDeniedException("Grafiką turi tik prižiūrėtojai.");
        return employee;
    }

    @GetMapping
    public Map<String, Object> mine(@RequestHeader(name = "Authorization", required = false) String token) {
        Employee employee = caretaker(token);
        List<WorkingHoursResponse> hours = new ArrayList<>();
        for (WorkingHours item : schedule.hours(employee, employee.getId())) hours.add(WorkingHoursResponse.from(item));
        List<TimeOffResponse> timeOff = new ArrayList<>();
        for (TimeOff item : schedule.timeOff(employee, employee.getId())) timeOff.add(TimeOffResponse.from(item));
        return Map.of("hours", hours, "timeOff", timeOff);
    }

    //one row per day, saving the same day again updates it
    @PostMapping("/hours")
    public WorkingHoursResponse saveHours(@RequestHeader(name = "Authorization", required = false) String token,
                                          @RequestBody WorkingHoursRequest request) {
        Employee employee = caretaker(token);
        WorkingHours hours = new WorkingHours();
        for (WorkingHours existing : schedule.hours(employee, employee.getId())) {
            if (existing.getDayOfWeek() == request.dayOfWeek()) hours = existing;
        }
        hours.setEmployee(employee);
        hours.setDayOfWeek(request.dayOfWeek());
        hours.setStartTime(request.startTime());
        hours.setEndTime(request.endTime());
        hours.setBreakStart(request.breakStart());
        hours.setBreakEnd(request.breakEnd());
        hours.setMaxPets(request.maxPets());
        return WorkingHoursResponse.from(schedule.saveHours(employee, hours));
    }

    @DeleteMapping("/hours/{id}")
    public ResponseEntity<Void> deleteHours(@RequestHeader(name = "Authorization", required = false) String token,
                                            @PathVariable("id") Long id) {
        schedule.deleteHours(caretaker(token), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/time-off")
    public ResponseEntity<TimeOffResponse> addTimeOff(@RequestHeader(name = "Authorization", required = false) String token,
                                                      @RequestBody TimeOffRequest request) {
        Employee employee = caretaker(token);
        TimeOff timeOff = new TimeOff();
        timeOff.setEmployee(employee);
        timeOff.setStartTime(request.startTime());
        timeOff.setEndTime(request.endTime());
        timeOff.setType(request.type());
        timeOff.setReason(request.reason());
        return ResponseEntity.status(201).body(TimeOffResponse.from(schedule.saveTimeOff(employee, timeOff)));
    }

    @DeleteMapping("/time-off/{id}")
    public ResponseEntity<Void> deleteTimeOff(@RequestHeader(name = "Authorization", required = false) String token,
                                              @PathVariable("id") Long id) {
        schedule.deleteTimeOff(caretaker(token), id);
        return ResponseEntity.noContent().build();
    }
}
