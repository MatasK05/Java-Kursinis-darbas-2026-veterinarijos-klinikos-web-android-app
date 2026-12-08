package com.mkam.kursinis.desktop;

import com.mkam.kursinis.model.Company;
import com.mkam.kursinis.model.Employee;
import com.mkam.kursinis.service.CompanyService;
import com.mkam.kursinis.service.RatingService;
import com.mkam.kursinis.service.RatingService.Rating;
import com.mkam.kursinis.db.Transactions;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import java.util.HashMap;
import java.util.Map;

//caretakers of the company and their schedules
public class StaffTab implements RefreshableTab {
    private final CompanyService companies = new CompanyService();
    private final TableView<Employee> table = new TableView<>();
    private final Tab tab = new Tab("Prižiūrėtojai");
    private Map<Long, Rating> ratings = new HashMap<>();

    public StaffTab() {
        table.getColumns().add(Ui.column("Vardas, pavardė", Employee::getFullName, 170));
        table.getColumns().add(Ui.column("Prisijungimas", Employee::getUsername, 120));
        table.getColumns().add(Ui.column("Įmonė", e -> e.getCompany().getName(), 150));
        table.getColumns().add(Ui.column("Pareigos", Employee::getPosition, 120));
        table.getColumns().add(Ui.column("Specializacija", Employee::getSpecialization, 160));
        table.getColumns().add(Ui.column("Įvertinimas", e -> ratings.getOrDefault(e.getId(), new Rating(0, 0)), 130));
        table.getColumns().add(Ui.column("Užblokuotas", Employee::isBlocked, 90));

        Button create = new Button("Naujas prižiūrėtojas");
        Button edit = new Button("Redaguoti");
        Button schedule = new Button("Darbo grafikas");
        create.setOnAction(event -> {
            Company fixed = Session.isAdmin() ? null : Session.getCompany();
            if (UserEditor.open(Employee.class, null, false, fixed)) refresh();
        });
        edit.setOnAction(event -> {
            Employee employee = selected();
            if (employee != null && UserEditor.open(Employee.class, employee, false, Session.getCompany())) refresh();
        });
        schedule.setOnAction(event -> {
            Employee employee = selected();
            if (employee != null) ScheduleWindow.open(employee);
        });
        table.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && selected() != null) ScheduleWindow.open(selected());
        });
        Ui.primary(create);
        BorderPane root = new BorderPane(table);
        root.setTop(Ui.heading("Prižiūrėtojai", "Dukart spustelėkite prižiūrėtoją, kad atvertumėte jo darbo grafiką ir atostogas."));
        root.setBottom(Ui.toolbar(create, edit, schedule));
        tab.setContent(root);
    }

    @Override
    public Tab getTab() {
        return tab;
    }

    @Override
    public void refresh() {
        try {
            ratings = Transactions.read(em -> new RatingService().caretakerRatings(em));
            table.getItems().setAll(companies.caretakers(Session.getUser()));
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }

    private Employee selected() {
        Employee employee = table.getSelectionModel().getSelectedItem();
        if (employee == null) Ui.info("Pasirinkite prižiūrėtoją sąraše.");
        return employee;
    }
}
