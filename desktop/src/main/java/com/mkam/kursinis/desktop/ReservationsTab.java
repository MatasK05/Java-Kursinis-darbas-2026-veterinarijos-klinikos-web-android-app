package com.mkam.kursinis.desktop;

import com.mkam.kursinis.model.Reservation;
import com.mkam.kursinis.model.ReservationStatus;
import com.mkam.kursinis.model.Review;
import com.mkam.kursinis.service.MessageService;
import com.mkam.kursinis.service.ReservationService;
import com.mkam.kursinis.service.ReviewService;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

//reservations of the company (all for admin), status changes, chat and report
public class ReservationsTab implements RefreshableTab {
    private final ReservationService reservations = new ReservationService();
    private final MessageService messages = new MessageService();
    private final TableView<Reservation> table = Tables.reservations();
    private final ComboBox<Object> statusFilter = new ComboBox<>();
    private final TextField textFilter = new TextField();
    private final ComboBox<ReservationStatus> nextStatus = new ComboBox<>();
    private final Tab tab = new Tab("Rezervacijos");
    private Map<Long, Long> unread = new HashMap<>();

    public ReservationsTab() {
        table.getColumns().add(Ui.column("Neperskaitytos", r -> unread.getOrDefault(r.getId(), 0L), 100));
        //reservations with unread messages are bold
        table.setRowFactory(view -> new TableRow<>() {
            @Override
            protected void updateItem(Reservation reservation, boolean empty) {
                super.updateItem(reservation, empty);
                boolean hasUnread = !empty && reservation != null && unread.getOrDefault(reservation.getId(), 0L) > 0;
                getStyleClass().remove("unread");
                if (hasUnread) getStyleClass().add("unread");
            }
        });
        statusFilter.getItems().add("Visos būsenos");
        statusFilter.getItems().addAll(ReservationStatus.values());
        statusFilter.getSelectionModel().selectFirst();
        statusFilter.setOnAction(event -> refresh());
        textFilter.setPromptText("Paieška: gyvūnas, savininkas, paslauga");
        textFilter.setOnAction(event -> refresh());
        Button filter = new Button("Filtruoti");
        filter.setOnAction(event -> refresh());

        nextStatus.setPromptText("Nauja būsena");
        table.getSelectionModel().selectedItemProperty().addListener((observable, before, reservation) -> fillNextStatuses(reservation));
        Button change = Ui.primary(new Button("Keisti būseną"));
        change.setOnAction(event -> changeStatus());
        Button chat = new Button("Pokalbis");
        chat.setOnAction(event -> {
            Reservation reservation = selected();
            if (reservation == null) return;
            ChatWindow.open(reservation);
            refresh();
        });
        Button report = new Button("Vykdymo ataskaita");
        report.setOnAction(event -> {
            Reservation reservation = selected();
            if (reservation == null) return;
            ReportWindow.open(reservation);
            refresh();
        });
        Button reviews = new Button("Atsiliepimai");
        reviews.setOnAction(event -> showReviews());
        Button edit = new Button("Redaguoti (admin)");
        edit.setVisible(Session.isAdmin());
        edit.setManaged(Session.isAdmin());
        edit.setOnAction(event -> {
            Reservation reservation = selected();
            if (reservation != null && ReservationEditor.open(reservation, false)) refresh();
        });

        textFilter.setPrefColumnCount(22);
        FlowPane filters = Ui.toolbar(new Label("Būsena:"), statusFilter, textFilter, filter);
        FlowPane actions = Ui.toolbar(nextStatus, change, chat, report, reviews, edit);
        VBox top = new VBox(Ui.heading("Rezervacijos", "Geltonai paryškintos rezervacijos turi neperskaitytų žinučių. "
                + "Būseną galima keisti tik leistina tvarka, pvz., iš „Laukia patvirtinimo“ į „Patvirtinta“."), filters);
        BorderPane root = new BorderPane(table);
        root.setTop(top);
        root.setBottom(actions);
        tab.setContent(root);
    }

    @Override
    public Tab getTab() {
        return tab;
    }

    @Override
    public void refresh() {
        try {
            ReservationStatus status = statusFilter.getValue() instanceof ReservationStatus value ? value : null;
            unread = messages.unreadCounts(Session.getUser());
            List<Reservation> found = reservations.listFor(Session.getUser(), status);
            table.getItems().setAll(filterText(found));
            table.refresh();
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }

    private List<Reservation> filterText(List<Reservation> found) {
        String text = textFilter.getText().trim().toLowerCase(Locale.ROOT);
        if (text.isEmpty()) return found;
        List<Reservation> result = new ArrayList<>();
        for (Reservation reservation : found) {
            String row = (reservation.getPet().getName() + " " + reservation.getClient().getFullName() + " "
                    + reservation.getService().getName()).toLowerCase(Locale.ROOT);
            if (row.contains(text)) result.add(reservation);
        }
        return result;
    }

    //only statuses allowed from the current one
    private void fillNextStatuses(Reservation reservation) {
        nextStatus.getItems().clear();
        if (reservation == null) return;
        for (ReservationStatus status : ReservationStatus.values()) {
            if (reservation.getStatus().canChangeTo(status)) nextStatus.getItems().add(status);
        }
    }

    private void changeStatus() {
        Reservation reservation = selected();
        if (reservation == null) return;
        if (nextStatus.getValue() == null) {
            Ui.info("Pasirinkite naują būseną. Iš būsenos „" + reservation.getStatus() + "“ galima: " + nextStatus.getItems());
            return;
        }
        try {
            reservations.changeStatus(Session.getUser(), reservation.getId(), nextStatus.getValue());
            refresh();
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }

    private void showReviews() {
        Reservation reservation = selected();
        if (reservation == null) return;
        try {
            List<Review> list = new ReviewService().forReservation(Session.getUser(), reservation.getId());
            StringBuilder text = new StringBuilder();
            for (Review review : list) {
                text.append(review.getAuthor().getFullName()).append(": ").append(review.getRating()).append("/5");
                if (review.getPetBehaviourRating() != null)
                    text.append(", gyvūno elgesys ").append(review.getPetBehaviourRating()).append("/5");
                text.append(review.isActive() ? "" : " (paslėptas)").append("\n").append(Ui.text(review.getComment())).append("\n\n");
            }
            Ui.info(list.isEmpty() ? "Atsiliepimų dar nėra. Jie rašomi po įvykdytos rezervacijos." : text.toString());
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }

    private Reservation selected() {
        Reservation reservation = table.getSelectionModel().getSelectedItem();
        if (reservation == null) Ui.info("Pasirinkite rezervaciją sąraše.");
        return reservation;
    }
}
