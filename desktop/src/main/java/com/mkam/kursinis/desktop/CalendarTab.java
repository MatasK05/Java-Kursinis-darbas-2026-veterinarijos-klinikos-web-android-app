package com.mkam.kursinis.desktop;

import com.mkam.kursinis.model.Service;
import com.mkam.kursinis.service.AvailabilityService;
import com.mkam.kursinis.service.AvailabilityService.TimeSlot;
import com.mkam.kursinis.service.CompanyService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

//week calendar that shows free times of a service
public class CalendarTab implements RefreshableTab {
    private static final LocalTime FIRST = LocalTime.of(7, 0);
    private static final LocalTime LAST = LocalTime.of(20, 0);
    private final AvailabilityService availability = new AvailabilityService();
    private final ComboBox<Service> service = new ComboBox<>();
    private final GridPane grid = new GridPane();
    private final Label weekLabel = new Label();
    private final Tab tab = new Tab("Kalendorius");
    private LocalDate weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

    public CalendarTab() {
        service.setPromptText("Pasirinkite paslaugą");
        service.setOnAction(event -> drawWeek());
        Button previous = new Button("◀ Ankstesnė savaitė");
        Button next = new Button("Kita savaitė ▶");
        previous.setOnAction(event -> {
            weekStart = weekStart.minusWeeks(1);
            drawWeek();
        });
        next.setOnAction(event -> {
            weekStart = weekStart.plusWeeks(1);
            drawWeek();
        });
        HBox controls = new HBox(10, new Label("Paslauga:"), service, previous, next, weekLabel);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.getStyleClass().add("toolbar");
        weekLabel.getStyleClass().add("calendar-head");
        grid.setHgap(3);
        grid.setVgap(3);
        grid.setPadding(new Insets(10));
        Label free = new Label(" 2 laisv. ");
        Label closed = new Label(" užimta ");
        free.getStyleClass().add("slot-free");
        closed.getStyleClass().add("slot-closed");
        HBox legend = new HBox(8, free, new Label("laisvas laikas (laisvų vietų skaičius)"), closed,
                new Label("užimta, pertrauka, atostogos arba nedirbama"));
        legend.setAlignment(Pos.CENTER_LEFT);
        legend.getStyleClass().add("toolbar");
        VBox top = new VBox(Ui.heading("Savaitės kalendorius", "Užveskite pelę ant laisvo laiko, kad pamatytumėte, kurie prižiūrėtojai tada laisvi."), controls);
        BorderPane root = new BorderPane(new ScrollPane(grid));
        root.setTop(top);
        root.setBottom(legend);
        tab.setContent(root);
    }

    @Override
    public Tab getTab() {
        return tab;
    }

    @Override
    public void refresh() {
        try {
            Service selected = service.getValue();
            service.getItems().setAll(new CompanyService().services(Session.getUser()));
            for (Service item : service.getItems()) {
                if (selected != null && item.getId().equals(selected.getId())) service.setValue(item);
            }
            if (service.getValue() == null && !service.getItems().isEmpty()) service.getSelectionModel().selectFirst();
            drawWeek();
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }

    private void drawWeek() {
        grid.getChildren().clear();
        weekLabel.setText(weekStart + " – " + weekStart.plusDays(6));
        if (service.getValue() == null) return;
        try {
            for (int day = 0; day < 7; day++) {
                LocalDate date = weekStart.plusDays(day);
                String name = date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("lt"));
                Label head = header(name + " " + date.getMonthValue() + "-" + date.getDayOfMonth());
                if (date.equals(LocalDate.now())) head.getStyleClass().add("calendar-today");
                grid.add(head, day + 1, 0);
                drawDay(day + 1, availability.freeSlots(service.getValue().getId(), date));
            }
            int row = 1;
            for (LocalTime time = FIRST; time.isBefore(LAST); time = time.plusMinutes(30)) {
                grid.add(header(time.toString()), 0, row);
                row++;
            }
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }

    //one column, free places of all caretakers are added together
    private void drawDay(int column, List<TimeSlot> slots) {
        Map<LocalTime, Integer> free = new HashMap<>();
        Map<LocalTime, String> names = new HashMap<>();
        for (TimeSlot slot : slots) {
            LocalTime start = slot.start().toLocalTime();
            free.merge(start, slot.freePlaces(), Integer::sum);
            names.merge(start, slot.employeeName() + " (" + slot.freePlaces() + ")", (a, b) -> a + "\n" + b);
        }
        int row = 1;
        for (LocalTime time = FIRST; time.isBefore(LAST); time = time.plusMinutes(30)) {
            Integer places = free.get(time);
            Label cell = new Label(places == null ? "" : places + " laisv.");
            cell.setMinSize(105, 22);
            cell.setAlignment(Pos.CENTER);
            cell.getStyleClass().add(places == null ? "slot-closed" : "slot-free");
            if (places != null) cell.setTooltip(new Tooltip(names.get(time)));
            grid.add(cell, column, row);
            row++;
        }
    }

    private Label header(String text) {
        Label label = new Label(text);
        label.setMinWidth(60);
        label.getStyleClass().add("calendar-head");
        return label;
    }
}
