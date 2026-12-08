package com.mkam.kursinis.desktop;

import com.mkam.kursinis.model.Service;
import com.mkam.kursinis.service.CompanyService;
import com.mkam.kursinis.service.ReservationService;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;

//manager: services of own company, admin: all services
public class ServicesTab implements RefreshableTab {
    private final CompanyService companies = new CompanyService();
    private final TableView<Service> table = new TableView<>();
    private final Tab tab = new Tab("Paslaugos");

    public ServicesTab() {
        table.getColumns().add(Ui.column("Pavadinimas", Service::getName, 180));
        table.getColumns().add(Ui.column("Įmonė", s -> s.getCompany().getName(), 140));
        table.getColumns().add(Ui.column("Tipas", Service::getType, 140));
        table.getColumns().add(Ui.column("Kaina, €", Service::getPrice, 70));
        table.getColumns().add(Ui.column("Trukmė, min.", Service::getDurationMinutes, 90));
        table.getColumns().add(Ui.column("Vieta", Service::getLocation, 120));
        table.getColumns().add(Ui.column("Gyvūnai", s -> s.getAllowedSpecies() + " " + s.getAllowedSizes(), 200));
        table.getColumns().add(Ui.column("Prižiūrėtojai", s -> s.getCaretakers().size(), 90));
        table.getColumns().add(Ui.column("Būsena", ServicesTab::status, 140));
        table.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) edit();
        });

        Button create = new Button("Nauja paslauga");
        Button edit = new Button("Redaguoti");
        Button toggle = new Button("Laikinai neteikiama / teikiama");
        Button delete = new Button("Ištrinti");
        Button history = new Button("Rezervacijų istorija");
        create.setOnAction(event -> {
            if (ServiceEditor.open(null, false)) refresh();
        });
        edit.setOnAction(event -> edit());
        toggle.setOnAction(event -> toggleUnavailable());
        delete.setOnAction(event -> delete());
        history.setOnAction(event -> history());
        Ui.primary(create);
        Ui.danger(delete);
        BorderPane root = new BorderPane(table);
        root.setTop(Ui.heading("Paslaugos", "Dukart spustelėkite paslaugą, kad ją redaguotumėte. "
                + "Paslauga, kuri jau turi rezervacijų, neištrinama - ji pažymima neaktyvia."));
        root.setBottom(Ui.toolbar(create, edit, toggle, delete, history));
        tab.setContent(root);
    }

    private static String status(Service service) {
        if (!service.isActive()) return "Neaktyvi";
        if (service.isTemporarilyUnavailable()) return "Laikinai neteikiama";
        return "Teikiama";
    }

    @Override
    public Tab getTab() {
        return tab;
    }

    @Override
    public void refresh() {
        try {
            table.getItems().setAll(companies.services(Session.getUser()));
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }

    private Service selected() {
        Service service = table.getSelectionModel().getSelectedItem();
        if (service == null) Ui.info("Pasirinkite paslaugą sąraše.");
        return service;
    }

    private void edit() {
        Service service = selected();
        if (service != null && ServiceEditor.open(service, false)) refresh();
    }

    private void toggleUnavailable() {
        Service service = selected();
        if (service == null) return;
        try {
            companies.setUnavailable(Session.getUser(), service.getId(), !service.isTemporarilyUnavailable());
            refresh();
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }

    //service with reservations is only marked inactive
    private void delete() {
        Service service = selected();
        if (service == null || !Ui.confirm("Ištrinti paslaugą „" + service.getName() + "“?")) return;
        try {
            boolean deleted = companies.deleteService(Session.getUser(), service.getId());
            if (!deleted) Ui.info("Paslauga turi rezervacijų, todėl ji neištrinta, o pažymėta kaip neaktyvi.");
            refresh();
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }

    private void history() {
        Service service = selected();
        if (service == null) return;
        try {
            Tables.showReservations("Rezervacijų istorija: " + service.getName(),
                    new ReservationService().historyForService(Session.getUser(), service.getId()));
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }
}
