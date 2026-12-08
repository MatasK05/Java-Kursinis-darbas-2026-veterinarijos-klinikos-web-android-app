package com.mkam.kursinis.desktop;

import com.mkam.kursinis.model.*;
import com.mkam.kursinis.service.CompanyService;
import com.mkam.kursinis.service.DataStore;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

//one form for all four user types
public final class UserEditor {
    private UserEditor() {
    }

    //fixedCompany is used when a manager creates own caretaker
    public static boolean open(Class<? extends User> type, User existing, boolean readOnly, Company fixedCompany) {
        User user = existing != null ? existing : newUser(type);
        FormDialog form = new FormDialog(existing == null ? "Naujas naudotojas: " + user.getRole() : "Naudotojas: " + user.getRole(), readOnly);
        TextField username = form.add("Prisijungimo vardas *", new TextField(user.getUsername()));
        PasswordField password = form.add(existing == null ? "Slaptažodis *" : "Naujas slaptažodis", new PasswordField());
        if (existing != null) form.addNote("Palikite slaptažodį tuščią, jei jo keisti nereikia.");
        TextField name = form.add("Vardas *", new TextField(user.getName()));
        TextField surname = form.add("Pavardė *", new TextField(user.getSurname()));
        TextField email = form.add("El. paštas", new TextField(user.getEmail()));
        TextField phone = form.add("Telefonas", new TextField(user.getPhoneNumber()));
        CheckBox blocked = form.add("Užblokuotas", new CheckBox("negali prisijungti ir rezervuoti"));
        blocked.setSelected(user.isBlocked());
        blocked.setDisable(!Session.isAdmin());

        TextField city = new TextField();
        TextField latitude = new TextField();
        TextField longitude = new TextField();
        ComboBox<Company> company = new ComboBox<>();
        TextField position = new TextField();
        TextField specialization = new TextField();
        if (user instanceof Client client) {
            city.setText(client.getCity());
            latitude.setText(Ui.field(client.getLatitude()));
            longitude.setText(Ui.field(client.getLongitude()));
            form.add("Miestas", city);
            form.add("Platuma", latitude);
            form.add("Ilguma", longitude);
        }
        if (user instanceof Employee || user instanceof Manager) {
            //choices come from the database
            company.getItems().setAll(new CompanyService().companiesFor(Session.getUser()));
            Company current = user instanceof Employee employee ? employee.getCompany() : ((Manager) user).getCompany();
            selectCompany(company, current != null ? current : fixedCompany);
            company.setDisable(fixedCompany != null || !Session.isAdmin());
            form.add("Įmonė *", company);
        }
        if (user instanceof Employee employee) {
            position.setText(employee.getPosition());
            specialization.setText(employee.getSpecialization());
            form.add("Pareigos", position);
            form.add("Specializacija", specialization);
        }

        return form.show(() -> {
            user.setUsername(username.getText());
            user.setNewPassword(password.getText());
            user.setName(name.getText());
            user.setSurname(surname.getText());
            user.setEmail(email.getText());
            user.setPhoneNumber(phone.getText());
            user.setBlocked(blocked.isSelected());
            if (user instanceof Client client) {
                client.setCity(city.getText());
                client.setLatitude(Ui.number(latitude, "Platuma"));
                client.setLongitude(Ui.number(longitude, "Ilguma"));
                com.mkam.kursinis.service.Validation.checkCoordinates(client.getLatitude(), client.getLongitude());
            }
            if (user instanceof Employee employee) {
                employee.setCompany(company.getValue());
                employee.setPosition(position.getText());
                employee.setSpecialization(specialization.getText());
                new CompanyService().saveCaretaker(Session.getUser(), employee);
                return;
            }
            if (user instanceof Manager manager) manager.setCompany(company.getValue());
            new DataStore().save(user);
        });
    }

    private static User newUser(Class<? extends User> type) {
        if (type == Employee.class) return new Employee();
        if (type == Manager.class) return new Manager();
        if (type == Admin.class) return new Admin();
        return new Client();
    }

    private static void selectCompany(ComboBox<Company> box, Company company) {
        if (company == null) return;
        for (Company item : box.getItems()) {
            if (item.getId().equals(company.getId())) box.setValue(item);
        }
    }
}
