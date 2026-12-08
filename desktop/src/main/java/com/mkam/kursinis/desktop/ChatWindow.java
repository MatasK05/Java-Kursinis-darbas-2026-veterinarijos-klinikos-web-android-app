package com.mkam.kursinis.desktop;

import com.mkam.kursinis.model.Message;
import com.mkam.kursinis.model.Reservation;
import com.mkam.kursinis.model.User;
import com.mkam.kursinis.service.AccessRules;
import com.mkam.kursinis.service.MessageService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

//messages of one reservation, new messages are highlighted
public class ChatWindow {
    private final MessageService messages = new MessageService();
    private final Reservation reservation;
    private final ListView<Message> list = new ListView<>();
    private final Set<Long> unreadIds = new HashSet<>();

    private ChatWindow(Reservation reservation) {
        this.reservation = reservation;
    }

    public static void open(Reservation reservation) {
        new ChatWindow(reservation).show();
    }

    private void show() {
        User user = Session.getUser();
        boolean participant = AccessRules.isParticipant(user, reservation);
        list.setCellFactory(view -> new MessageCell());
        ComboBox<Object> recipient = new ComboBox<>();
        recipient.getItems().add("Visiems dalyviams");
        for (User person : messages.participants(reservation)) {
            if (!person.getId().equals(user.getId())) recipient.getItems().add(person);
        }
        recipient.getSelectionModel().selectFirst();
        TextArea text = new TextArea();
        text.setPrefRowCount(3);
        text.setWrapText(true);
        text.setPromptText(participant ? "Žinutės tekstas" : "Administratorius pokalbį tik peržiūri");
        Button send = new Button("Siųsti");
        Button edit = new Button("Redaguoti mano žinutę");
        send.setDisable(!participant);
        text.setDisable(!participant);
        send.setOnAction(event -> {
            try {
                Long recipientId = recipient.getValue() instanceof User person ? person.getId() : null;
                messages.send(user, reservation.getId(), recipientId, text.getText());
                text.clear();
                load();
            } catch (RuntimeException error) {
                Ui.error(error);
            }
        });
        edit.setOnAction(event -> editSelected());
        Ui.primary(send);
        HBox controls = new HBox(10, new Label("Gavėjas:"), recipient, send, edit);
        controls.setAlignment(Pos.CENTER_LEFT);
        VBox bottom = new VBox(8, text, controls, Ui.hint("Geltonai pažymėtos žinutės - neperskaitytos iki šio atidarymo."));
        bottom.getStyleClass().add("toolbar");
        bottom.setPadding(new Insets(10));
        list.getStyleClass().add("chat-list");
        BorderPane root = new BorderPane(list);
        root.setTop(Ui.heading("Pokalbis · rezervacija #" + reservation.getId(), reservation + " · " + reservation.getStatus()));
        root.setBottom(bottom);
        Stage stage = new Stage();
        stage.setTitle("Pokalbis");
        stage.initOwner(MainApplication.getPrimaryStage());
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setScene(Ui.styled(new Scene(root, 660, 600)));
        load();
        stage.showAndWait();
    }

    private void load() {
        try {
            List<Message> chat = messages.openChat(Session.getUser(), reservation.getId());
            //remember which were new, they stay highlighted while the window is open
            for (Message message : chat) {
                if (messages.isUnreadFor(Session.getUser(), message)) unreadIds.add(message.getId());
            }
            list.getItems().setAll(chat);
            list.scrollTo(chat.size());
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }

    private void editSelected() {
        Message selected = list.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Ui.info("Pasirinkite savo žinutę.");
            return;
        }
        Ui.askText("Žinutės redagavimas", "Naujas tekstas", selected.getText()).ifPresent(text -> {
            try {
                messages.edit(Session.getUser(), selected.getId(), text);
                load();
            } catch (RuntimeException error) {
                Ui.error(error);
            }
        });
    }

    //own messages on the right, others on the left
    private HBox bubble(Message message) {
        boolean mine = message.getSender().getId().equals(Session.getUser().getId());
        String to = message.getRecipient() == null ? "visiems" : message.getRecipient().getFullName();
        String edited = message.isEdited() ? " · redaguota " + Ui.text(message.getEditedAt()) : "";
        String read = message.getReadAt() == null ? "neperskaityta" : "perskaityta " + Ui.text(message.getReadAt());
        Label meta = new Label(message.getSender().getFullName() + " → " + to + " · " + Ui.text(message.getSentAt()) + edited);
        Label body = new Label(message.getText());
        Label state = new Label(read);
        meta.getStyleClass().add("bubble-meta");
        state.getStyleClass().add("bubble-meta");
        body.setWrapText(true);
        VBox box = new VBox(3, meta, body, state);
        box.setMaxWidth(440);
        box.getStyleClass().add(mine ? "bubble-mine" : "bubble-other");
        if (unreadIds.contains(message.getId())) box.getStyleClass().add("bubble-unread");
        HBox row = new HBox(box);
        row.setAlignment(mine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        return row;
    }

    private class MessageCell extends ListCell<Message> {
        @Override
        protected void updateItem(Message message, boolean empty) {
            super.updateItem(message, empty);
            setText(null);
            if (empty || message == null) {
                setGraphic(null);
                return;
            }
            setGraphic(bubble(message));
        }
    }
}
