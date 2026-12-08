package com.mkam.kursinis.desktop;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.Modality;
import javafx.stage.Stage;

//modal window with "label - field" rows and save / cancel buttons
public class FormDialog {
    private final Stage stage = new Stage();
    private final GridPane grid = new GridPane();
    private final Label title = new Label();
    private final boolean readOnly;
    private int row;
    private boolean saved;

    public FormDialog(String title, boolean readOnly) {
        this.readOnly = readOnly;
        stage.setTitle(readOnly ? title + " (peržiūra)" : title);
        this.title.setText(readOnly ? title + " · peržiūra" : title);
        this.title.getStyleClass().add("section-title");
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initOwner(MainApplication.getPrimaryStage());
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(14));
        ColumnConstraints labels = new ColumnConstraints(170);
        ColumnConstraints fields = new ColumnConstraints();
        fields.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(labels, fields);
    }

    public <T extends Node> T add(String label, T control) {
        Label text = new Label(label);
        text.setWrapText(true);
        grid.add(text, 0, row);
        grid.add(control, 1, row);
        row++;
        return control;
    }

    public void addNote(String note) {
        grid.add(Ui.hint(note), 0, row, 2, 1);
        row++;
    }

    //onSave throws an exception when the input is wrong, then the window stays open
    public boolean show(Runnable onSave) {
        Button save = Ui.primary(new Button("Išsaugoti"));
        save.setDefaultButton(true);
        Button cancel = new Button(readOnly ? "Uždaryti" : "Atšaukti");
        cancel.setCancelButton(true);
        save.setVisible(!readOnly);
        save.setManaged(!readOnly);
        save.setOnAction(event -> {
            try {
                onSave.run();
                saved = true;
                stage.close();
            } catch (RuntimeException error) {
                Ui.error(error);
            }
        });
        cancel.setOnAction(event -> stage.close());
        if (readOnly) grid.setDisable(true);
        HBox buttons = new HBox(10, save, cancel);
        buttons.getStyleClass().add("toolbar");
        buttons.setPadding(new Insets(10, 14, 10, 14));
        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        BorderPane root = new BorderPane(scroll);
        title.setPadding(new Insets(14, 14, 0, 14));
        root.setTop(title);
        root.setBottom(buttons);
        stage.setScene(Ui.styled(new Scene(root, 620, Math.min(180 + row * 42, 740))));
        stage.showAndWait();
        return saved;
    }
}
