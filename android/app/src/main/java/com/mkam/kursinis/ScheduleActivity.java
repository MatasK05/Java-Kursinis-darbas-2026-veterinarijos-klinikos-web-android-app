package com.mkam.kursinis;

import static com.mkam.kursinis.Utils.SCHEDULE_URL;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Spinner;

import androidx.appcompat.app.AlertDialog;

import com.google.gson.JsonObject;
import com.mkam.kursinis.model.Schedule;
import com.mkam.kursinis.model.TimeOff;
import com.mkam.kursinis.model.WorkingHours;

//caretaker: working days, breaks, max pets and vacations
public class ScheduleActivity extends BaseActivity {
    private static final String TIME = "\\d{2}:\\d{2}";
    private static final String DATE_TIME = "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_schedule, "Darbo grafikas", "Pagal jį klientams rodomi laisvi laikai");
        if (!requireLogin()) return;
        Option.fill(this, findViewById(R.id.daySpinner), Options.days());
        Option.fill(this, findViewById(R.id.typeSpinner), Options.timeOffTypes());
        load();
    }

    private void load() {
        Utils.request(this, SCHEDULE_URL, null, "GET", response -> show(Utils.GSON.fromJson(response, Schedule.class)));
    }

    private void show(Schedule schedule) {
        LinearLayout hours = findViewById(R.id.hoursList);
        hours.removeAllViews();
        if (schedule.hours.isEmpty()) Cards.empty(hours, "Darbo dienų dar nėra.");
        for (WorkingHours day : schedule.hours) {
            String pause = day.breakStart == null ? "be pertraukos" : "pertrauka " + Utils.time(day.breakStart) + "–" + Utils.time(day.breakEnd);
            String dayName = day.dayName.substring(0, 1).toUpperCase() + day.dayName.substring(1);
            View card = Cards.add(hours, dayName, "iki " + day.maxPets + " gyv.",
                    Utils.time(day.startTime) + "–" + Utils.time(day.endTime) + " · " + pause, false, null);
            card.setOnLongClickListener(v -> delete(SCHEDULE_URL + "/hours/" + day.id, day.dayName));
        }
        LinearLayout timeOff = findViewById(R.id.timeOffList);
        timeOff.removeAllViews();
        if (schedule.timeOff.isEmpty()) Cards.empty(timeOff, "Suplanuotų atostogų nėra.");
        for (TimeOff item : schedule.timeOff) {
            View card = Cards.add(timeOff, item.typeLabel, null, Utils.date(item.startTime) + " – " + Utils.date(item.endTime)
                    + (item.reason == null ? "" : "\n" + item.reason), false, null);
            card.setOnLongClickListener(v -> delete(SCHEDULE_URL + "/time-off/" + item.id, item.typeLabel));
        }
    }

    public void saveHours(View view) {
        String start = text(R.id.startField);
        String end = text(R.id.endField);
        String breakStart = text(R.id.breakStartField);
        String breakEnd = text(R.id.breakEndField);
        if (!start.matches(TIME) || !end.matches(TIME)) {
            Utils.toast(this, "Darbo laikas rašomas HH:mm, pvz., 08:00.");
            return;
        }
        if (breakStart.isEmpty() != breakEnd.isEmpty() || (!breakStart.isEmpty() && (!breakStart.matches(TIME) || !breakEnd.matches(TIME)))) {
            Utils.toast(this, "Pertraukai įveskite abu laikus HH:mm arba palikite tuščius.");
            return;
        }
        JsonObject json = new JsonObject();
        json.addProperty("dayOfWeek", Option.selected((Spinner) findViewById(R.id.daySpinner)));
        json.addProperty("startTime", start);
        json.addProperty("endTime", end);
        json.addProperty("breakStart", breakStart.isEmpty() ? null : breakStart);
        json.addProperty("breakEnd", breakEnd.isEmpty() ? null : breakEnd);
        String maxPets = text(R.id.maxPetsField);
        json.addProperty("maxPets", maxPets.isEmpty() ? 1 : Integer.parseInt(maxPets));
        Utils.request(this, SCHEDULE_URL + "/hours", Utils.GSON.toJson(json), "POST", response -> {
            Utils.toast(this, "Darbo diena išsaugota.");
            load();
        });
    }

    public void saveTimeOff(View view) {
        String from = text(R.id.fromField);
        String to = text(R.id.toField);
        if (!from.matches(DATE_TIME) || !to.matches(DATE_TIME)) {
            Utils.toast(this, "Laikas rašomas yyyy-MM-dd HH:mm, pvz., 2026-12-24 00:00.");
            return;
        }
        JsonObject json = new JsonObject();
        json.addProperty("startTime", from.replace(' ', 'T'));
        json.addProperty("endTime", to.replace(' ', 'T'));
        json.addProperty("type", Option.selected((Spinner) findViewById(R.id.typeSpinner)));
        json.addProperty("reason", text(R.id.reasonField));
        Utils.request(this, SCHEDULE_URL + "/time-off", Utils.GSON.toJson(json), "POST", response -> {
            Utils.toast(this, "Nedarbo laikas pridėtas.");
            load();
        });
    }

    private boolean delete(String url, String name) {
        new AlertDialog.Builder(this)
                .setTitle("Ištrinti „" + name + "“?")
                .setPositiveButton("Ištrinti", (dialog, which) -> Utils.request(this, url, null, "DELETE", response -> load()))
                .setNegativeButton("Atšaukti", null)
                .show();
        return true;
    }
}
