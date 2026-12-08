package com.mkam.kursinis.desktop;

import com.mkam.kursinis.model.Address;
import com.mkam.kursinis.model.Company;
import com.mkam.kursinis.service.CompanyService;
import com.mkam.kursinis.service.DataStore;
import com.mkam.kursinis.service.Validation;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

//company profile together with its address
public final class CompanyEditor {
    private CompanyEditor() {
    }

    public static boolean open(Company existing, boolean readOnly) {
        Company company = existing != null ? new DataStore().find(Company.class, existing.getId()) : new Company();
        Address address = company.getAddress() != null ? company.getAddress() : new Address();
        FormDialog form = new FormDialog(existing == null ? "Nauja įmonė" : "Įmonė: " + company.getName(), readOnly);
        TextField name = form.add("Pavadinimas *", new TextField(company.getName()));
        TextField code = form.add("Įmonės kodas *", new TextField(company.getCompanyCode()));
        TextArea description = form.add("Aprašymas", new TextArea(company.getDescription()));
        description.setPrefRowCount(3);
        description.setWrapText(true);
        TextField webSite = form.add("Svetainė", new TextField(company.getWebSite()));
        TextField phone = form.add("Telefonas", new TextField(company.getPhoneNumber()));
        form.addNote("Adresas (naudojamas paieškai pagal miestą ir atstumą)");
        TextField street = form.add("Gatvė", new TextField(address.getStreet()));
        TextField city = form.add("Miestas", new TextField(address.getCity()));
        TextField postalCode = form.add("Pašto kodas", new TextField(address.getPostalCode()));
        TextField country = form.add("Šalis", new TextField(address.getCountry() == null ? "Lietuva" : address.getCountry()));
        TextField latitude = form.add("Platuma", new TextField(Ui.field(address.getLatitude())));
        TextField longitude = form.add("Ilguma", new TextField(Ui.field(address.getLongitude())));

        return form.show(() -> {
            company.setName(name.getText());
            company.setCompanyCode(code.getText());
            company.setDescription(description.getText());
            company.setWebSite(webSite.getText());
            company.setPhoneNumber(phone.getText());
            //address is optional, empty street means no address
            if (street.getText().isBlank()) {
                company.setAddress(null);
            } else {
                address.setStreet(street.getText());
                address.setCity(city.getText());
                address.setPostalCode(postalCode.getText());
                address.setCountry(country.getText());
                address.setLatitude(Ui.number(latitude, "Platuma"));
                address.setLongitude(Ui.number(longitude, "Ilguma"));
                Validation.validate(address);
                company.setAddress(address);
            }
            new CompanyService().saveCompany(Session.getUser(), company);
        });
    }

    public static boolean openAddress(Address existing, boolean readOnly) {
        Address address = existing != null ? existing : new Address();
        FormDialog form = new FormDialog("Adresas", readOnly);
        TextField street = form.add("Gatvė *", new TextField(address.getStreet()));
        TextField city = form.add("Miestas *", new TextField(address.getCity()));
        TextField postalCode = form.add("Pašto kodas", new TextField(address.getPostalCode()));
        TextField country = form.add("Šalis *", new TextField(address.getCountry() == null ? "Lietuva" : address.getCountry()));
        TextField latitude = form.add("Platuma", new TextField(Ui.field(address.getLatitude())));
        TextField longitude = form.add("Ilguma", new TextField(Ui.field(address.getLongitude())));
        return form.show(() -> {
            address.setStreet(street.getText());
            address.setCity(city.getText());
            address.setPostalCode(postalCode.getText());
            address.setCountry(country.getText());
            address.setLatitude(Ui.number(latitude, "Platuma"));
            address.setLongitude(Ui.number(longitude, "Ilguma"));
            new DataStore().save(address);
        });
    }
}
