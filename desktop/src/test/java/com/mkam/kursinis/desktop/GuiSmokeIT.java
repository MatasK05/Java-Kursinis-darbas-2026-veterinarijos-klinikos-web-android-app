package com.mkam.kursinis.desktop;

import com.mkam.kursinis.db.Database;
import com.mkam.kursinis.model.*;
import com.mkam.kursinis.service.DataStore;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import javax.imageio.ImageIO;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

//starts the real windows, opens every tab and editor, saves screenshots and closes dialogs automatically
@EnabledIfSystemProperty(named = "kursinis.integration", matches = "true")
class GuiSmokeIT {
    private static final List<String> errors = new ArrayList<>();
    private static File shots;
    private static Stage stage;
    private static String nextName = "dialog";

    @BeforeAll
    static void start() throws Exception {
        shots = new File(System.getProperty("kursinis.shots", "target/shots"));
        shots.mkdirs();
        CountDownLatch started = new CountDownLatch(1);
        Platform.startup(started::countDown);
        started.await();
        Platform.setImplicitExit(false);
        onFx(() -> {
            try {
                stage = new Stage();
                new MainApplication().start(stage);
            } catch (Exception error) {
                throw new RuntimeException(error);
            }
            //closes every extra window after a moment, error alerts are remembered
            Timeline closer = new Timeline(new KeyFrame(Duration.millis(900), event -> closeDialogs()));
            closer.setCycleCount(Timeline.INDEFINITE);
            closer.play();
        });
    }

    @AfterAll
    static void stop() {
        Database.disconnect();
    }

    private static void closeDialogs() {
        for (Window window : new ArrayList<>(Window.getWindows())) {
            if (window == stage || !window.isShowing()) continue;
            Scene scene = window.getScene();
            if (scene.getRoot() instanceof DialogPane pane && "Veiksmo atlikti nepavyko".equals(pane.getHeaderText()))
                errors.add(nextName + ": " + pane.getContentText());
            save(scene, nextName);
            window.hide();
        }
    }

    private static void save(Scene scene, String name) {
        try {
            WritableImage image = scene.snapshot(null);
            ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", new File(shots, name + ".png"));
        } catch (Exception error) {
            errors.add("screenshot " + name + ": " + error);
        }
    }

    private static void onFx(Runnable action) throws Exception {
        CountDownLatch done = new CountDownLatch(1);
        Throwable[] failure = new Throwable[1];
        Platform.runLater(() -> {
            try {
                action.run();
            } catch (Throwable error) {
                failure[0] = error;
            } finally {
                done.countDown();
            }
        });
        assertTrue(done.await(60, TimeUnit.SECONDS), "FX step timed out");
        if (failure[0] != null) throw new AssertionError(failure[0]);
    }

    private static void login(String username) throws Exception {
        onFx(() -> {
            ((TextField) stage.getScene().lookup("#usernameField")).setText(username);
            ((PasswordField) stage.getScene().lookup("#passwordField")).setText("Demo12345!");
            ((Button) stage.getScene().lookup("#loginButton")).fire();
        });
        onFx(() -> assertNotNull(stage.getScene().lookup("#tabs"), "main window not opened for " + username));
    }

    private static void visitTabs(String prefix) throws Exception {
        int count = ((TabPane) stage.getScene().lookup("#tabs")).getTabs().size();
        for (int index = 0; index < count; index++) {
            int selected = index;
            onFx(() -> ((TabPane) stage.getScene().lookup("#tabs")).getSelectionModel().select(selected));
            Thread.sleep(300);
            onFx(() -> {
                Tab tab = ((TabPane) stage.getScene().lookup("#tabs")).getTabs().get(selected);
                save(stage.getScene(), prefix + "_tab" + selected + "_" + tab.getText().replace(' ', '_'));
            });
        }
    }

    private static void dialog(String name, Runnable open) throws Exception {
        nextName = name;
        onFx(open);
    }

    private static void logout() throws Exception {
        onFx(() -> {
            try {
                MainApplication.showLogin();
            } catch (Exception error) {
                throw new RuntimeException(error);
            }
        });
    }

    @Test
    void adminAndManagerWindows() throws Exception {
        //caretaker can not use the desktop app
        onFx(() -> {
            ((TextField) stage.getScene().lookup("#usernameField")).setText("demo_rasa");
            ((PasswordField) stage.getScene().lookup("#passwordField")).setText("Demo12345!");
            ((Button) stage.getScene().lookup("#loginButton")).fire();
        });
        onFx(() -> {
            assertNull(stage.getScene().lookup("#tabs"));
            save(stage.getScene(), "login_caretaker_refused");
        });

        login("demo_admin");
        visitTabs("admin");
        DataStore store = new DataStore();
        Service service = store.list(Service.class, "kirpimas").get(0);
        Reservation reservation = null;
        for (Reservation item : store.list(Reservation.class, "")) {
            if (item.getStatus() == ReservationStatus.IN_PROGRESS) reservation = item;
        }
        Reservation active = reservation;
        Employee employee = store.list(Employee.class, "rasa").get(0);
        dialog("admin_user_editor", () -> UserEditor.open(Client.class, store.list(Client.class, "jonas").get(0), false, null));
        dialog("admin_company_editor", () -> CompanyEditor.open(store.list(Company.class, "letena").get(0), false));
        dialog("admin_pet_editor", () -> PetEditor.open(store.list(Pet.class, "Rikis").get(0), true));
        dialog("admin_service_editor", () -> ServiceEditor.open(service, false));
        dialog("admin_reservation_editor", () -> ReservationEditor.open(active, false));
        dialog("admin_review_editor", () -> ReviewEditor.open(store.list(Review.class, "").get(0), false));
        dialog("admin_chat", () -> ChatWindow.open(active));
        dialog("admin_report", () -> ReportWindow.open(active));
        dialog("admin_schedule", () -> ScheduleWindow.open(employee));
        logout();

        login("demo_vadovas1");
        visitTabs("manager");
        dialog("manager_chat", () -> ChatWindow.open(active));
        dialog("manager_service_editor", () -> ServiceEditor.open(service, false));
        dialog("manager_new_caretaker", () -> UserEditor.open(Employee.class, null, false, Session.getCompany()));
        logout();

        assertTrue(errors.isEmpty(), "error alerts: " + errors);
    }
}
