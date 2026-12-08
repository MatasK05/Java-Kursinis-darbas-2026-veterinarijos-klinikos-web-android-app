package com.mkam.kursinis.desktop;

import com.mkam.kursinis.model.Employee;
import com.mkam.kursinis.model.TimeOff;
import com.mkam.kursinis.model.TimeOffType;
import com.mkam.kursinis.model.WorkingHours;
import com.mkam.kursinis.service.ScheduleService;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.Locale;

//work days, hours, breaks, max pets, vacations and unavailable times
public class ScheduleWindow {
    private final ScheduleService schedule = new ScheduleService();
    private final Employee employee;
    private final TableView<WorkingHours> hoursTable = new TableView<>();
    private final TableView<TimeOff> timeOffTable = new TableView<>();

    private ScheduleWindow(Employee employee) {
        this.employee = employee;
    }

    public static void open(Employee employee) {
        new ScheduleWindow(employee).show();
    }

    private void show() {
        hoursTable.getColumns().add(Ui.column("Diena", WorkingHours::getDayName, 110));
        hoursTable.getColumns().add(Ui.column("Nuo", WorkingHours::getStartTime, 70));
        hoursTable.getColumns().add(Ui.column("Iki", WorkingHours::getEndTime, 70));
        hoursTable.getColumns().add(Ui.column("Pertrauka nuo", WorkingHours::getBreakStart, 100));
        hoursTable.getColumns().add(Ui.column("Pertrauka iki", WorkingHours::getBreakEnd, 100));
        hoursTable.getColumns().add(Ui.column("Gyvūnų vienu metu", WorkingHours::getMaxPets, 130));
        hoursTable.setPrefHeight(220);

        ComboBox<DayOfWeek> day = new ComboBox<>();
        day.getItems().setAll(DayOfWeek.values());
        day.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(DayOfWeek value) {
                return value == null ? "" : value.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("lt"));
            }

            @Override
            public DayOfWeek fromString(String text) {
                return null;
            }
        });
        TextField from = Ui.timeField(null);
        TextField to = Ui.timeField(null);
        TextField breakFrom = Ui.timeField(null);
        TextField breakTo = Ui.timeField(null);
        Spinner<Integer> maxPets = new Spinner<>(1, 50, 1);
        maxPets.setPrefWidth(70);
        Button saveDay = new Button("Išsaugoti dieną");
        Button removeDay = new Button("Pašalinti dieną");
        //selected row goes into the form
        hoursTable.getSelectionModel().selectedItemProperty().addListener((observable, before, hours) -> {
            if (hours == null) return;
            day.setValue(hours.getDayOfWeek());
            from.setText(Ui.field(hours.getStartTime()));
            to.setText(Ui.field(hours.getEndTime()));
            breakFrom.setText(Ui.field(hours.getBreakStart()));
            breakTo.setText(Ui.field(hours.getBreakEnd()));
            maxPets.getValueFactory().setValue(hours.getMaxPets());
        });
        saveDay.setOnAction(event -> run(() -> {
            WorkingHours hours = new WorkingHours();
            //same day is updated, not added twice
            for (WorkingHours existing : hoursTable.getItems()) {
                if (existing.getDayOfWeek() == day.getValue()) hours = existing;
            }
            hours.setEmployee(employee);
            hours.setDayOfWeek(day.getValue());
            hours.setStartTime(Ui.time(from, "Darbo pradžia", true));
            hours.setEndTime(Ui.time(to, "Darbo pabaiga", true));
            hours.setBreakStart(Ui.time(breakFrom, "Pertraukos pradžia", false));
            hours.setBreakEnd(Ui.time(breakTo, "Pertraukos pabaiga", false));
            hours.setMaxPets(maxPets.getValue());
            schedule.saveHours(Session.getUser(), hours);
        }));
        removeDay.setOnAction(event -> {
            WorkingHours selected = hoursTable.getSelectionModel().getSelectedItem();
            if (selected != null) run(() -> schedule.deleteHours(Session.getUser(), selected.getId()));
        });
        HBox hoursForm = new HBox(6, day, new Label("nuo"), from, new Label("iki"), to,
                new Label("pertrauka"), breakFrom, new Label("-"), breakTo, new Label("gyv."), maxPets);

        timeOffTable.getColumns().add(Ui.column("Tipas", TimeOff::getType, 160));
        timeOffTable.getColumns().add(Ui.column("Nuo", TimeOff::getStartTime, 140));
        timeOffTable.getColumns().add(Ui.column("Iki", TimeOff::getEndTime, 140));
        timeOffTable.getColumns().add(Ui.column("Priežastis", TimeOff::getReason, 200));
        timeOffTable.setPrefHeight(160);
        ComboBox<TimeOffType> type = new ComboBox<>();
        type.getItems().setAll(TimeOffType.values());
        type.getSelectionModel().selectFirst();
        DatePicker startDate = Ui.datePicker(null);
        TextField startTime = Ui.timeField(java.time.LocalTime.of(0, 0));
        DatePicker endDate = Ui.datePicker(null);
        TextField endTime = Ui.timeField(java.time.LocalTime.of(0, 0));
        TextField reason = new TextField();
        reason.setPromptText("Priežastis");
        Button addTimeOff = new Button("Pridėti laikotarpį");
        Button removeTimeOff = new Button("Pašalinti laikotarpį");
        addTimeOff.setOnAction(event -> run(() -> {
            TimeOff timeOff = new TimeOff();
            timeOff.setEmployee(employee);
            timeOff.setType(type.getValue());
            timeOff.setStartTime(Ui.dateTime(startDate, startTime, "Pradžia", true));
            timeOff.setEndTime(Ui.dateTime(endDate, endTime, "Pabaiga", true));
            timeOff.setReason(reason.getText());
            schedule.saveTimeOff(Session.getUser(), timeOff);
        }));
        removeTimeOff.setOnAction(event -> {
            TimeOff selected = timeOffTable.getSelectionModel().getSelectedItem();
            if (selected != null) run(() -> schedule.deleteTimeOff(Session.getUser(), selected.getId()));
        });
        HBox timeOffForm = new HBox(6, type, new Label("nuo"), startDate, startTime, new Label("iki"), endDate, endTime);

        VBox root = new VBox(8,
                new Label("Prižiūrėtojas: " + employee.getFullName()),
                new Label("Darbo dienos, valandos ir pertraukos"), hoursTable, hoursForm, new HBox(10, saveDay, removeDay),
                new Separator(),
                new Label("Atostogos ir laikas, kai paslaugos neteikiamos"), timeOffTable, timeOffForm,
                new HBox(10, reason, addTimeOff, removeTimeOff));
        root.setPadding(new Insets(12));
        Stage stage = new Stage();
        stage.setTitle("Darbo grafikas");
        stage.initOwner(MainApplication.getPrimaryStage());
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setScene(Ui.styled(new Scene(root, 860, 680)));
        load();
        stage.showAndWait();
    }

    private void load() {
        try {
            hoursTable.getItems().setAll(schedule.hours(Session.getUser(), employee.getId()));
            timeOffTable.getItems().setAll(schedule.timeOff(Session.getUser(), employee.getId()));
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }

    private void run(Runnable action) {
        try {
            action.run();
            load();
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }
}
