package com.mkam.kursinis.desktop;

import com.mkam.kursinis.model.*;
import com.mkam.kursinis.service.ReportService;
import com.mkam.kursinis.service.Validation;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;
import java.time.LocalDateTime;

//service execution: times, description, km, feeding, photos and incidents
public class ReportWindow {
    private final ReportService reports = new ReportService();
    private final Reservation reservation;
    private final DatePicker startDate = Ui.datePicker(null);
    private final TextField startTime = Ui.timeField(null);
    private final DatePicker endDate = Ui.datePicker(null);
    private final TextField endTime = Ui.timeField(null);
    private final TextArea description = new TextArea();
    private final TextField walkedKm = new TextField();
    private final CheckBox fed = new CheckBox("Gyvūnas pamaitintas");
    private final ListView<ReportPhoto> photos = new ListView<>();
    private final ImageView preview = new ImageView();
    private final ListView<Incident> incidents = new ListView<>();
    private final Label statusLabel = new Label();

    private ReportWindow(Reservation reservation) {
        this.reservation = reservation;
    }

    public static void open(Reservation reservation) {
        new ReportWindow(reservation).show();
    }

    private void show() {
        boolean walking = reservation.getService().getType() == ServiceType.WALKING;
        walkedKm.setDisable(!walking);
        walkedKm.setPromptText(walking ? "pvz., 3,5" : "tik vedžiojimui");
        description.setPrefRowCount(4);
        description.setWrapText(true);
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.addRow(0, new Label("Pradžia"), startDate, startTime);
        grid.addRow(1, new Label("Pabaiga"), endDate, endTime);
        grid.addRow(2, new Label("Nueita, km"), walkedKm, fed);
        grid.add(new Label("Atlikti veiksmai"), 0, 3);
        grid.add(description, 1, 3, 2, 1);

        Button start = new Button("Pradėti paslaugą");
        Button finish = new Button("Baigti paslaugą");
        Button save = new Button("Išsaugoti ataskaitą");
        start.setOnAction(event -> run(() -> reports.start(Session.getUser(), reservation.getId())));
        finish.setOnAction(event -> run(() -> reports.finish(Session.getUser(), reservation.getId())));
        save.setOnAction(event -> run(this::save));

        preview.setFitWidth(260);
        preview.setFitHeight(200);
        preview.setPreserveRatio(true);
        photos.setPrefHeight(140);
        photos.getSelectionModel().selectedItemProperty().addListener((observable, before, photo) -> showPhoto(photo));
        Button addPhoto = new Button("Pridėti nuotrauką...");
        addPhoto.setOnAction(event -> addPhoto());

        incidents.setPrefHeight(110);
        Button addIncident = new Button("Registruoti incidentą");
        Button clearIncident = new Button("Pažymėti išspręstu");
        addIncident.setOnAction(event -> Ui.askText("Incidentas", "Aprašykite incidentą ar problemą", "")
                .ifPresent(text -> run(() -> reports.addIncident(Session.getUser(), reservation.getId(), text))));
        clearIncident.setOnAction(event -> {
            Incident selected = incidents.getSelectionModel().getSelectedItem();
            if (selected != null) run(() -> reports.changeIncident(Session.getUser(), selected.getId(), IncidentStatus.CLEARED));
        });

        VBox root = new VBox(10,
                new Label(reservation + " · " + reservation.getEmployee().getFullName()),
                statusLabel, grid, new HBox(10, start, finish, save),
                new Separator(), new Label("Gyvūno nuotraukos"), new HBox(10, photos, preview), addPhoto,
                new Separator(), new Label("Incidentai ir problemos"), incidents, new HBox(10, addIncident, clearIncident));
        root.setPadding(new Insets(12));
        Stage stage = new Stage();
        stage.setTitle("Paslaugos vykdymas");
        stage.initOwner(MainApplication.getPrimaryStage());
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setScene(Ui.styled(new Scene(new ScrollPane(root), 680, 720)));
        load();
        stage.showAndWait();
    }

    private void load() {
        try {
            ServiceReport report = reports.getReport(Session.getUser(), reservation.getId());
            Reservation current = report.getReservation();
            statusLabel.setText("Būsena: " + current.getStatus());
            setDateTime(startDate, startTime, report.getActualStart());
            setDateTime(endDate, endTime, report.getActualEnd());
            description.setText(report.getDescription());
            walkedKm.setText(Ui.field(report.getWalkedKm()));
            fed.setSelected(report.isFed());
            photos.getItems().setAll(reports.photos(Session.getUser(), reservation.getId()));
            incidents.getItems().setAll(reports.incidents(Session.getUser(), reservation.getId()));
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }

    private void save() {
        LocalDateTime begin = Ui.dateTime(startDate, startTime, "Pradžia", false);
        LocalDateTime end = Ui.dateTime(endDate, endTime, "Pabaiga", false);
        reports.save(Session.getUser(), reservation.getId(), description.getText(),
                Ui.decimal(walkedKm, "Nueitas atstumas", false), fed.isSelected(), begin, end);
    }

    //file chooser dialog for the photo
    private void addPhoto() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Pasirinkite gyvūno nuotrauką");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Nuotraukos", "*.jpg", "*.jpeg", "*.png"));
        File file = chooser.showOpenDialog(MainApplication.getPrimaryStage());
        if (file == null) return;
        try {
            if (file.length() > Validation.MAX_PHOTO_BYTES) {
                Ui.info("Nuotrauka per didelė (" + file.length() / 1024 + " KB). Didžiausias dydis 700 KB.");
                return;
            }
            byte[] data = Files.readAllBytes(file.toPath());
            run(() -> reports.addPhoto(Session.getUser(), reservation.getId(), file.getName(), data));
        } catch (Exception error) {
            Ui.error(new IllegalArgumentException("Failo nepavyko perskaityti."));
        }
    }

    private void showPhoto(ReportPhoto photo) {
        if (photo == null) {
            preview.setImage(null);
            return;
        }
        preview.setImage(new Image(new ByteArrayInputStream(photo.getData())));
    }

    private void run(Runnable action) {
        try {
            action.run();
            load();
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }

    private void setDateTime(DatePicker date, TextField time, LocalDateTime value) {
        date.setValue(value == null ? null : value.toLocalDate());
        time.setText(value == null ? "" : Ui.field(value.toLocalTime().withSecond(0).withNano(0)));
    }
}
