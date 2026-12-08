package com.mkam.kursinis.desktop;

import com.mkam.kursinis.db.Database;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApplication extends Application {
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        stage.setTitle("Gyvūnų priežiūros sistema");
        showLogin();
        stage.show();
    }

    public static void showLogin() throws Exception {
        FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("login-view.fxml"));
        primaryStage.setScene(Ui.styled(new Scene(loader.load(), 640, 380)));
        primaryStage.setMinWidth(600);
        primaryStage.setMinHeight(360);
        primaryStage.centerOnScreen();
    }

    public static void showMain() throws Exception {
        FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("main-view.fxml"));
        primaryStage.setScene(Ui.styled(new Scene(loader.load(), 1200, 760)));
        primaryStage.setMinWidth(960);
        primaryStage.setMinHeight(620);
        primaryStage.centerOnScreen();
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    //release resources
    @Override
    public void stop() {
        Database.disconnect();
    }
}
