package com.mkam.kursinis.desktop;

import com.mkam.kursinis.model.*;
import com.mkam.kursinis.service.DataStore;
import com.mkam.kursinis.service.ReservationService;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

//full reservation edit for the admin, the calendar is still checked
public final class ReservationEditor {
    private ReservationEditor() {
    }

    public static boolean open(Reservation existing, boolean readOnly) {
        DataStore store = new DataStore();
        Reservation reservation = existing != null ? existing : new Reservation();
        FormDialog form = new FormDialog("Rezervacija", readOnly);
        ComboBox<Client> client = form.add("Klientas *", new ComboBox<>());
        client.getItems().setAll(store.list(Client.class, ""));
        ComboBox<Pet> pet = form.add("Gyvūnas *", new ComboBox<>());
        List<Pet> allPets = store.list(Pet.class, "");
        ComboBox<Service> service = form.add("Paslauga *", new ComboBox<>());
        service.getItems().setAll(store.list(Service.class, ""));
        ComboBox<Employee> employee = form.add("Prižiūrėtojas *", new ComboBox<>());
        LocalDateTime start = reservation.getStartTime();
        DatePicker date = form.add("Data *", Ui.datePicker(start == null ? null : start.toLocalDate()));
        TextField time = form.add("Pradžia *", Ui.timeField(start == null ? null : start.toLocalTime()));
        ComboBox<ReservationStatus> status = form.add("Būsena *", new ComboBox<>());
        status.getItems().setAll(ReservationStatus.values());
        status.setValue(reservation.getStatus());
        TextArea notes = form.add("Pastabos", new TextArea(reservation.getNotes()));
        notes.setPrefRowCount(3);
        form.addNote("Pabaiga apskaičiuojama pagal paslaugos trukmę.");

        //pets of the chosen client, caretakers of the chosen service
        Runnable loadPets = () -> {
            List<Pet> pets = new ArrayList<>();
            for (Pet item : allPets) {
                if (client.getValue() != null && item.getOwner().getId().equals(client.getValue().getId())) pets.add(item);
            }
            pet.getItems().setAll(pets);
        };
        Runnable loadCaretakers = () -> {
            employee.getItems().clear();
            if (service.getValue() != null) employee.getItems().setAll(service.getValue().getCaretakers());
        };
        client.setOnAction(event -> loadPets.run());
        service.setOnAction(event -> loadCaretakers.run());
        select(client, reservation.getClient());
        loadPets.run();
        select(pet, reservation.getPet());
        select(service, reservation.getService());
        loadCaretakers.run();
        select(employee, reservation.getEmployee());

        return form.show(() -> {
            if (service.getValue() == null) throw new IllegalArgumentException("Pasirinkite paslaugą.");
            LocalDateTime begin = Ui.dateTime(date, time, "Data", true);
            reservation.setClient(client.getValue());
            reservation.setPet(pet.getValue());
            reservation.setService(service.getValue());
            reservation.setEmployee(employee.getValue());
            reservation.setStartTime(begin);
            reservation.setEndTime(begin.plusMinutes(service.getValue().getDurationMinutes()));
            reservation.setStatus(status.getValue());
            reservation.setNotes(notes.getText());
            new ReservationService().saveByAdmin(Session.getUser(), reservation);
        });
    }

    private static <T extends Identifiable> void select(ComboBox<T> box, T value) {
        if (value == null) return;
        for (T item : box.getItems()) {
            if (item.getId().equals(value.getId())) box.setValue(item);
        }
    }
}
