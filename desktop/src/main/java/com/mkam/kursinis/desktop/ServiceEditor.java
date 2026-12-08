package com.mkam.kursinis.desktop;

import com.mkam.kursinis.model.*;
import com.mkam.kursinis.service.CompanyService;
import com.mkam.kursinis.service.DataStore;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

//manager creates and edits services of own company
public final class ServiceEditor {
    private ServiceEditor() {
    }

    public static boolean open(Service existing, boolean readOnly) {
        CompanyService companies = new CompanyService();
        Service service = existing != null ? new DataStore().find(Service.class, existing.getId()) : new Service();
        FormDialog form = new FormDialog(existing == null ? "Nauja paslauga" : "Paslauga: " + service.getName(), readOnly);
        ComboBox<Company> company = form.add("Įmonė *", new ComboBox<>());
        company.getItems().setAll(companies.companiesFor(Session.getUser()));
        Company current = service.getCompany() != null ? service.getCompany() : Session.getCompany();
        for (Company item : company.getItems()) {
            if (current != null && item.getId().equals(current.getId())) company.setValue(item);
        }
        company.setDisable(!Session.isAdmin() || existing != null);
        TextField name = form.add("Pavadinimas *", new TextField(service.getName()));
        TextArea description = form.add("Aprašymas", new TextArea(service.getDescription()));
        description.setPrefRowCount(3);
        description.setWrapText(true);
        ComboBox<ServiceType> type = form.add("Tipas *", new ComboBox<>());
        type.getItems().setAll(ServiceType.values());
        type.setValue(service.getType());
        TextField price = form.add("Kaina, € *", new TextField(Ui.field(service.getPrice())));
        TextField duration = form.add("Trukmė, min. *", new TextField(existing == null ? "60" : Integer.toString(service.getDurationMinutes())));
        ComboBox<ServiceLocation> location = form.add("Teikimo vieta *", new ComboBox<>());
        location.getItems().setAll(ServiceLocation.values());
        location.setValue(service.getLocation());

        //which pets are served
        Map<PetSpecies, CheckBox> speciesBoxes = new HashMap<>();
        FlowPane speciesPane = form.add("Gyvūnų rūšys *", new FlowPane(10, 6));
        for (PetSpecies species : PetSpecies.values()) {
            CheckBox box = new CheckBox(species.toString());
            box.setSelected(service.getAllowedSpecies().contains(species));
            speciesBoxes.put(species, box);
            speciesPane.getChildren().add(box);
        }
        Map<PetSize, CheckBox> sizeBoxes = new HashMap<>();
        FlowPane sizePane = form.add("Gyvūnų dydžiai *", new FlowPane(10, 6));
        for (PetSize size : PetSize.values()) {
            CheckBox box = new CheckBox(size.toString());
            box.setSelected(service.getAllowedSizes().contains(size));
            sizeBoxes.put(size, box);
            sizePane.getChildren().add(box);
        }

        //caretakers of the chosen company
        Map<Employee, CheckBox> caretakerBoxes = new HashMap<>();
        FlowPane caretakerPane = form.add("Prižiūrėtojai", new FlowPane(10, 6));
        Runnable loadCaretakers = () -> {
            caretakerBoxes.clear();
            caretakerPane.getChildren().clear();
            if (company.getValue() == null) return;
            Set<Long> assigned = new HashSet<>();
            for (Employee employee : service.getCaretakers()) assigned.add(employee.getId());
            for (Employee employee : companies.caretakersOfCompany(company.getValue().getId())) {
                CheckBox box = new CheckBox(employee.getFullName());
                box.setSelected(assigned.contains(employee.getId()));
                caretakerBoxes.put(employee, box);
                caretakerPane.getChildren().add(box);
            }
        };
        loadCaretakers.run();
        company.setOnAction(event -> loadCaretakers.run());

        CheckBox unavailable = form.add("Laikinai neteikiama", new CheckBox("klientai negali rezervuoti"));
        unavailable.setSelected(service.isTemporarilyUnavailable());
        CheckBox active = form.add("Aktyvi", new CheckBox("rodoma paieškoje"));
        active.setSelected(service.isActive());
        form.addNote("Paslaugos su rezervacijomis negalima ištrinti, ją galima tik pažymėti neaktyvia.");

        return form.show(() -> {
            service.setCompany(company.getValue());
            service.setName(name.getText());
            service.setDescription(description.getText());
            service.setType(type.getValue());
            service.setPrice(Ui.decimal(price, "Kaina", true));
            service.setDurationMinutes(Ui.integer(duration, "Trukmė"));
            service.setLocation(location.getValue());
            service.getAllowedSpecies().clear();
            for (Map.Entry<PetSpecies, CheckBox> entry : speciesBoxes.entrySet()) {
                if (entry.getValue().isSelected()) service.getAllowedSpecies().add(entry.getKey());
            }
            service.getAllowedSizes().clear();
            for (Map.Entry<PetSize, CheckBox> entry : sizeBoxes.entrySet()) {
                if (entry.getValue().isSelected()) service.getAllowedSizes().add(entry.getKey());
            }
            service.getCaretakers().clear();
            for (Map.Entry<Employee, CheckBox> entry : caretakerBoxes.entrySet()) {
                if (entry.getValue().isSelected()) service.getCaretakers().add(entry.getKey());
            }
            service.setTemporarilyUnavailable(unavailable.isSelected());
            service.setActive(active.isSelected());
            if (service.getCompany() == null) throw new IllegalArgumentException("Pasirinkite įmonę.");
            companies.saveService(Session.getUser(), service);
        });
    }
}
