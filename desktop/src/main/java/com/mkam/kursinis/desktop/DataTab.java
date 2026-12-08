package com.mkam.kursinis.desktop;

import com.mkam.kursinis.model.*;
import com.mkam.kursinis.service.DataStore;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import java.util.List;

//admin: every table of the system with create, view, edit, delete and filter
public class DataTab implements RefreshableTab {

    public enum Section {
        CLIENTS("Gyvūnų savininkai", Client.class),
        EMPLOYEES("Prižiūrėtojai", Employee.class),
        MANAGERS("Įmonių vadovai", Manager.class),
        ADMINS("Administratoriai", Admin.class),
        COMPANIES("Įmonės", Company.class),
        ADDRESSES("Adresai", Address.class),
        PETS("Gyvūnai", Pet.class),
        SERVICES("Paslaugos", Service.class),
        WORKING_HOURS("Darbo laikas", WorkingHours.class),
        TIME_OFF("Atostogos ir nedarbo laikas", TimeOff.class),
        RESERVATIONS("Rezervacijos", Reservation.class),
        MESSAGES("Žinutės", Message.class),
        REPORTS("Vykdymo ataskaitos", ServiceReport.class),
        PHOTOS("Nuotraukos", ReportPhoto.class),
        INCIDENTS("Incidentai", Incident.class),
        REVIEWS("Atsiliepimai", Review.class),
        COMMENTS("Komentarai", Comment.class);

        final String label;
        final Class<? extends Identifiable> type;

        Section(String label, Class<? extends Identifiable> type) {
            this.label = label;
            this.type = type;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final DataStore store = new DataStore();
    private final ListView<Section> sections = new ListView<>();
    private final TableView<Identifiable> table = new TableView<>();
    private final TextField filter = new TextField();
    private final Label countLabel = new Label();
    private final Tab tab = new Tab("Visi duomenys");

    public DataTab() {
        sections.getItems().setAll(Section.values());
        sections.setPrefWidth(210);
        sections.getStyleClass().add("side-menu");
        sections.getSelectionModel().selectedItemProperty().addListener((observable, before, section) -> {
            filter.clear();
            refresh();
        });
        table.getColumns().add(Ui.column("ID", Identifiable::getId, 60));
        table.getColumns().add(Ui.column("Įrašas", value -> value, 360));
        table.getColumns().add(Ui.column("Papildoma informacija", DataTab::summary, 420));
        table.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) open(true);
        });
        filter.setPromptText("Filtras");
        filter.setOnAction(event -> refresh());
        Button search = new Button("Filtruoti");
        Button clear = new Button("Valyti filtrą");
        search.setOnAction(event -> refresh());
        clear.setOnAction(event -> {
            filter.clear();
            refresh();
        });
        Button create = new Button("Sukurti");
        Button view = new Button("Peržiūrėti");
        Button edit = new Button("Redaguoti");
        Button delete = new Button("Ištrinti");
        Button reload = new Button("Atnaujinti");
        create.setOnAction(event -> create());
        view.setOnAction(event -> open(true));
        edit.setOnAction(event -> open(false));
        delete.setOnAction(event -> delete());
        reload.setOnAction(event -> refresh());
        Ui.primary(create);
        Ui.danger(delete);
        countLabel.getStyleClass().add("hint");
        VBox top = new VBox(Ui.heading("Visi sistemos duomenys", "Kairėje pasirinkite lentelę. Dukart spustelėjus įrašą, jis atidaromas peržiūrai."),
                Ui.toolbar(filter, search, clear, countLabel));
        BorderPane center = new BorderPane(table);
        center.setTop(top);
        center.setBottom(Ui.toolbar(create, view, edit, delete, reload));
        BorderPane root = new BorderPane(center);
        root.setLeft(sections);
        tab.setContent(root);
        sections.getSelectionModel().selectFirst();
    }

    @Override
    public Tab getTab() {
        return tab;
    }

    @Override
    public void refresh() {
        Section section = sections.getSelectionModel().getSelectedItem();
        if (section == null) return;
        try {
            List<? extends Identifiable> values = store.list(section.type, filter.getText());
            table.getItems().setAll(values);
            countLabel.setText("Įrašų: " + values.size());
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }

    @SuppressWarnings("unchecked")
    private void create() {
        Section section = sections.getSelectionModel().getSelectedItem();
        boolean saved = false;
        if (User.class.isAssignableFrom(section.type)) saved = UserEditor.open((Class<? extends User>) section.type, null, false, null);
        else if (section == Section.COMPANIES) saved = CompanyEditor.open(null, false);
        else if (section == Section.ADDRESSES) saved = CompanyEditor.openAddress(null, false);
        else if (section == Section.PETS) saved = PetEditor.open(null, false);
        else if (section == Section.SERVICES) saved = ServiceEditor.open(null, false);
        else if (section == Section.RESERVATIONS) saved = ReservationEditor.open(null, false);
        else if (section == Section.WORKING_HOURS || section == Section.TIME_OFF) chooseEmployee();
        else if (section == Section.REPORTS || section == Section.PHOTOS || section == Section.INCIDENTS) chooseReservation();
        else Ui.info(section.label + " kuria patys naudotojai: žinutes ir atsiliepimus rašo rezervacijos dalyviai, "
                    + "komentarus - skiltyje „Komentarai“.");
        if (saved) refresh();
    }

    //opens the editor that fits the record type
    @SuppressWarnings("unchecked")
    private void open(boolean readOnly) {
        Identifiable selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Ui.info("Pasirinkite įrašą lentelėje.");
            return;
        }
        Section section = sections.getSelectionModel().getSelectedItem();
        try {
            Identifiable value = store.find(section.type, selected.getId());
            boolean saved = false;
            if (value instanceof User user) saved = UserEditor.open((Class<? extends User>) section.type, user, readOnly, null);
            else if (value instanceof Company company) saved = CompanyEditor.open(company, readOnly);
            else if (value instanceof Address address) saved = CompanyEditor.openAddress(address, readOnly);
            else if (value instanceof Pet pet) saved = PetEditor.open(pet, readOnly);
            else if (value instanceof Service service) saved = ServiceEditor.open(service, readOnly);
            else if (value instanceof Reservation reservation) saved = ReservationEditor.open(reservation, readOnly);
            else if (value instanceof Review review) saved = ReviewEditor.open(review, readOnly);
            else if (value instanceof WorkingHours hours) ScheduleWindow.open(hours.getEmployee());
            else if (value instanceof TimeOff timeOff) ScheduleWindow.open(timeOff.getEmployee());
            else if (value instanceof Message message) ChatWindow.open(message.getReservation());
            else if (value instanceof ServiceReport report) ReportWindow.open(report.getReservation());
            else if (value instanceof ReportPhoto photo) ReportWindow.open(photo.getReport().getReservation());
            else if (value instanceof Incident incident) ReportWindow.open(incident.getReservation());
            else if (value instanceof Comment) Ui.info("Komentarų medis ir jų valdymas - skiltyje „Komentarai“.");
            if (saved || !readOnly) refresh();
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }

    private void delete() {
        Identifiable selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        if (!Ui.confirm("Ištrinti „" + selected + "“?")) return;
        try {
            boolean deleted = store.delete(sections.getSelectionModel().getSelectedItem().type, selected.getId());
            if (!deleted) Ui.info("Paslauga turi rezervacijų, todėl pažymėta kaip neaktyvi.");
            refresh();
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }

    private void chooseEmployee() {
        ChoiceDialog<Employee> dialog = new ChoiceDialog<>(null, store.list(Employee.class, ""));
        dialog.setTitle("Darbo grafikas");
        dialog.setHeaderText("Pasirinkite prižiūrėtoją");
        dialog.showAndWait().ifPresent(employee -> {
            ScheduleWindow.open(employee);
            refresh();
        });
    }

    private void chooseReservation() {
        ChoiceDialog<Reservation> dialog = new ChoiceDialog<>(null, store.list(Reservation.class, ""));
        dialog.setTitle("Vykdymo ataskaita");
        dialog.setHeaderText("Pasirinkite rezervaciją");
        dialog.showAndWait().ifPresent(reservation -> {
            ReportWindow.open(reservation);
            refresh();
        });
    }

    private static String summary(Identifiable value) {
        if (value instanceof Employee e) return "Įmonė: " + e.getCompany() + (e.isBlocked() ? " · UŽBLOKUOTAS" : "");
        if (value instanceof Manager m) return "Įmonė: " + m.getCompany() + (m.isBlocked() ? " · UŽBLOKUOTAS" : "");
        if (value instanceof Client c) return "Miestas: " + Ui.text(c.getCity()) + (c.isBlocked() ? " · UŽBLOKUOTAS" : "");
        if (value instanceof User u) return "El. paštas: " + Ui.text(u.getEmail());
        if (value instanceof Company c) return "Kodas: " + c.getCompanyCode() + " · " + Ui.text(c.getAddress());
        if (value instanceof Address a) return a.getPostalCode() + " · " + a.getCountry();
        if (value instanceof Pet p) return p.getSize() + " · savininkas " + p.getOwner().getFullName();
        if (value instanceof Service s) return s.getPrice() + " € · " + s.getDurationMinutes() + " min. · " + (s.isActive() ? "aktyvi" : "neaktyvi");
        if (value instanceof WorkingHours w) return w.getEmployee().getFullName();
        if (value instanceof TimeOff t) return t.getEmployee().getFullName() + " · " + Ui.text(t.getReason());
        if (value instanceof Reservation r) return r.getStatus() + " · " + r.getClient().getFullName();
        if (value instanceof Message m) return "Rezervacija #" + m.getReservation().getId() + (m.isRead() ? " · perskaityta" : " · NEPERSKAITYTA");
        if (value instanceof ServiceReport r) return "Pamaitintas: " + Ui.text(r.isFed()) + " · km: " + Ui.text(r.getWalkedKm());
        if (value instanceof ReportPhoto p) return p.getData().length / 1024 + " KB · " + p.getReport().getReservation();
        if (value instanceof Incident i) return i.getReservation().toString();
        if (value instanceof Review r) return r.getReservation() + (r.isActive() ? "" : " · paslėptas");
        if (value instanceof Comment c) return c.getCompany() + (c.getParent() == null ? "" : " · atsakymas į #" + c.getParent().getId());
        return "";
    }
}
