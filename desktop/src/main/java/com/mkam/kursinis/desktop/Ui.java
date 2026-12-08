package com.mkam.kursinis.desktop;

import com.mkam.kursinis.db.DbErrors;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.function.Function;

//small helpers shared by all windows
public final class Ui {
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final String STYLE = Ui.class.getResource("style.css").toExternalForm();

    private Ui() {
    }

    //every window uses the same stylesheet
    public static Scene styled(Scene scene) {
        scene.getStylesheets().add(STYLE);
        return scene;
    }

    public static <T extends Dialog<?>> T styled(T dialog) {
        dialog.getDialogPane().getStylesheets().add(STYLE);
        return dialog;
    }

    //light strip with buttons and filters
    public static FlowPane toolbar(Node... nodes) {
        FlowPane pane = new FlowPane(8, 8, nodes);
        pane.getStyleClass().add("toolbar");
        pane.setPadding(new Insets(8, 10, 8, 10));
        return pane;
    }

    public static Button primary(Button button) {
        button.getStyleClass().add("primary");
        return button;
    }

    public static Button danger(Button button) {
        button.getStyleClass().add("danger");
        return button;
    }

    //title and short explanation at the top of a tab
    public static VBox heading(String title, String hint) {
        Label label = new Label(title);
        label.getStyleClass().add("section-title");
        VBox box = new VBox(2, label, hint(hint));
        box.setPadding(new Insets(10, 12, 6, 12));
        return box;
    }

    public static Label hint(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("hint");
        label.setWrapText(true);
        return label;
    }

    public static void error(Throwable error) {
        Alert alert = new Alert(Alert.AlertType.ERROR, DbErrors.message(error), ButtonType.OK);
        alert.setTitle("Klaida");
        alert.setHeaderText("Veiksmo atlikti nepavyko");
        styled(alert).showAndWait();
    }

    public static void info(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setTitle("Informacija");
        alert.setHeaderText(null);
        styled(alert).showAndWait();
    }

    public static boolean confirm(String message) {
        ButtonType yes = new ButtonType("Taip", ButtonBar.ButtonData.OK_DONE);
        ButtonType no = new ButtonType("Ne", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, yes, no);
        alert.setTitle("Patvirtinimas");
        alert.setHeaderText(null);
        return styled(alert).showAndWait().orElse(no) == yes;
    }

    //multi-line text input dialog
    public static Optional<String> askText(String title, String header, String initial) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        TextArea area = new TextArea(initial == null ? "" : initial);
        area.setWrapText(true);
        area.setPrefRowCount(5);
        dialog.getDialogPane().setContent(new VBox(area));
        ButtonType ok = new ButtonType("Išsaugoti", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(ok, ButtonType.CANCEL);
        dialog.setResultConverter(button -> button == ok ? area.getText() : null);
        return styled(dialog).showAndWait();
    }

    public static <T> TableColumn<T, String> column(String title, Function<T, Object> value, double width) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(text(value.apply(cell.getValue()))));
        column.setPrefWidth(width);
        return column;
    }

    public static String text(Object value) {
        if (value == null) return "—";
        if (value instanceof LocalDateTime dateTime) return dateTime.format(DATE_TIME);
        if (value instanceof Boolean flag) return flag ? "Taip" : "Ne";
        return value.toString();
    }

    public static String field(Object value) {
        if (value == null) return "";
        if (value instanceof LocalTime time) return time.format(TIME);
        if (value instanceof BigDecimal number) return number.toPlainString();
        return value.toString();
    }

    public static BigDecimal decimal(TextField field, String label, boolean required) {
        String text = field.getText().trim().replace(',', '.');
        if (text.isEmpty()) {
            if (required) throw new IllegalArgumentException("Įveskite: " + label + ".");
            return null;
        }
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + ": įveskite skaičių, pvz., 12,50.");
        }
    }

    public static Double number(TextField field, String label) {
        BigDecimal value = decimal(field, label, false);
        return value == null ? null : value.doubleValue();
    }

    public static int integer(TextField field, String label) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + ": įveskite sveikąjį skaičių.");
        }
    }

    public static LocalTime time(TextField field, String label, boolean required) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            if (required) throw new IllegalArgumentException("Įveskite laiką: " + label + ".");
            return null;
        }
        try {
            return LocalTime.parse(text, TIME);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(label + ": laiko formatas HH:mm, pvz., 09:30.");
        }
    }

    public static LocalDateTime dateTime(DatePicker date, TextField time, String label, boolean required) {
        LocalDate day = date(date, label, required);
        if (day == null) return null;
        return day.atTime(time(time, label + " (laikas)", true));
    }

    public static LocalDate date(DatePicker picker, String label, boolean required) {
        String text = picker.getEditor().getText().trim();
        if (text.isEmpty()) {
            if (required) throw new IllegalArgumentException("Įveskite datą: " + label + ".");
            return null;
        }
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(label + ": datos formatas yyyy-MM-dd.");
        }
    }

    //date picker that shows yyyy-MM-dd
    public static DatePicker datePicker(LocalDate value) {
        DatePicker picker = new DatePicker(value);
        picker.setPromptText("yyyy-MM-dd");
        picker.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate date) {
                return date == null ? "" : date.toString();
            }

            @Override
            public LocalDate fromString(String text) {
                return text == null || text.isBlank() ? null : LocalDate.parse(text.trim());
            }
        });
        return picker;
    }

    public static TextField timeField(LocalTime value) {
        TextField field = new TextField(field(value));
        field.setPromptText("HH:mm");
        field.setPrefColumnCount(5);
        return field;
    }
}
