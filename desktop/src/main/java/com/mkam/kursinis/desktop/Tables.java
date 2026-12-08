package com.mkam.kursinis.desktop;

import com.mkam.kursinis.model.Reservation;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.util.List;
import java.util.Locale;

//table layouts used in more than one place
public final class Tables {
    private Tables() {
    }

    public static TableView<Reservation> reservations() {
        TableView<Reservation> table = new TableView<>();
        table.getColumns().add(Ui.column("ID", Reservation::getId, 50));
        table.getColumns().add(Ui.column("Pradžia", Reservation::getStartTime, 130));
        table.getColumns().add(Ui.column("Paslauga", r -> r.getService().getName(), 170));
        table.getColumns().add(Ui.column("Įmonė", r -> r.getService().getCompany().getName(), 140));
        table.getColumns().add(Ui.column("Gyvūnas", Reservation::getPet, 130));
        table.getColumns().add(Ui.column("Savininkas", r -> r.getClient().getFullName(), 140));
        table.getColumns().add(Ui.column("Prižiūrėtojas", r -> r.getEmployee().getFullName(), 140));
        TableColumn<Reservation, String> status = Ui.column("Būsena", Reservation::getStatus, 130);
        status.setCellFactory(column -> new StatusCell());
        table.getColumns().add(status);
        table.setPlaceholder(new Label("Rezervacijų nėra."));
        return table;
    }

    //status text has its own colour, for example status-pending
    private static class StatusCell extends TableCell<Reservation, String> {
        @Override
        protected void updateItem(String text, boolean empty) {
            super.updateItem(text, empty);
            getStyleClass().removeIf(name -> name.startsWith("status-"));
            Reservation reservation = getTableRow() == null ? null : getTableRow().getItem();
            if (empty || reservation == null) {
                setText(null);
                return;
            }
            setText(text);
            getStyleClass().add("status-" + reservation.getStatus().name().toLowerCase(Locale.ROOT));
        }
    }

    public static void showReservations(String title, List<Reservation> reservations) {
        TableView<Reservation> table = reservations();
        table.getItems().setAll(reservations);
        Stage stage = new Stage();
        stage.setTitle(title);
        stage.initOwner(MainApplication.getPrimaryStage());
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setScene(Ui.styled(new Scene(table, 1150, 420)));
        stage.showAndWait();
    }
}
